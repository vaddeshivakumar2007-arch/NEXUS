import React, { createContext, useState, useEffect, useCallback } from 'react';
import authService from '../services/authService';
import { STORAGE_KEYS } from '../utils/constants';

export const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(() => localStorage.getItem(STORAGE_KEYS.AUTH_TOKEN));
  const [isLoading, setIsLoading] = useState(true);
  const [authError, setAuthError] = useState(null);

  /**
   * Initializes and validates authentication state on application startup or refresh.
   */
  const checkAuthStatus = useCallback(async () => {
    const savedToken = localStorage.getItem(STORAGE_KEYS.AUTH_TOKEN);
    if (!savedToken) {
      setUser(null);
      setToken(null);
      setIsLoading(false);
      return;
    }

    try {
      // Validates token against backend /api/user/me
      const userProfile = await authService.getCurrentUser();
      setUser(userProfile);
      setToken(savedToken);
    } catch (err) {
      // Token is expired or invalid
      localStorage.removeItem(STORAGE_KEYS.AUTH_TOKEN);
      localStorage.removeItem(STORAGE_KEYS.USER_DATA);
      setUser(null);
      setToken(null);
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    checkAuthStatus();
  }, [checkAuthStatus]);

  /**
   * Authenticates user credentials with POST /api/auth/login,
   * stores JWT token securely in localStorage, and loads the user profile.
   */
  const login = async (email, password) => {
    setAuthError(null);
    try {
      const authResponse = await authService.login(email, password);
      const jwtToken = authResponse.token;

      // 1. Store token in localStorage
      localStorage.setItem(STORAGE_KEYS.AUTH_TOKEN, jwtToken);
      setToken(jwtToken);

      // 2. Hydrate full user profile via GET /api/user/me
      try {
        const profile = await authService.getCurrentUser();
        setUser(profile);
      } catch {
        // Fallback to auth response payload
        setUser({
          id: authResponse.id,
          username: authResponse.username,
          email: authResponse.email,
          role: authResponse.role
        });
      }

      return authResponse;
    } catch (err) {
      setAuthError(err.message || 'Invalid email or password.');
      throw err;
    }
  };

  /**
   * Registers a new account via POST /api/auth/register.
   */
  const register = async (username, email, password) => {
    setAuthError(null);
    try {
      return await authService.register(username, email, password);
    } catch (err) {
      setAuthError(err.message || 'Registration failed.');
      throw err;
    }
  };

  /**
   * Clears session token and resets authentication state.
   */
  const logout = () => {
    localStorage.removeItem(STORAGE_KEYS.AUTH_TOKEN);
    localStorage.removeItem(STORAGE_KEYS.USER_DATA);
    setToken(null);
    setUser(null);
    setAuthError(null);
  };

  const value = {
    user,
    token,
    isAuthenticated: !!token && !!user,
    isLoading,
    authError,
    login,
    register,
    logout,
    checkAuthStatus
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export default AuthContext;
