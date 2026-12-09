"""
NEXUS Machine Learning Risk Intelligence - Feature Extractor
Deterministic, RFC 3986-compliant URL feature extraction.
"""

import re
from urllib.parse import urlparse
from typing import Dict, Any, List

FEATURE_NAMES = [
    "url_length",
    "host_length",
    "path_length",
    "query_length",
    "dot_count",
    "subdomain_count",
    "hyphen_count",
    "special_char_count",
    "digit_count",
    "is_ip_address",
    "is_https",
    "query_param_count",
    "has_at_symbol",
    "has_percent_encoding",
    "suspicious_keyword_count",
    "has_suspicious_tld",
    "has_non_standard_port",
]

IPV4_PATTERN = re.compile(r"^(\d{1,3}\.){3}\d{1,3}$")
SPECIAL_CHARS = set("_@?=&%~+!$*;")
SUSPICIOUS_TLDS = {
    ".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".gq",
    ".buzz", ".fit", ".icu", ".work", ".cn", ".rest", ".live"
}
KNOWN_KEYWORDS = [
    "login", "signin", "verify", "verification", "account", "password",
    "secure", "update", "banking", "wallet", "free", "prize", "winner",
    "credential", "admin", "recover", "authenticate", "webscr", "ebayisapi"
]


def extract_url_features(raw_url: str) -> Dict[str, Any]:
    """
    Extracts 17 deterministic numeric security features from an untrusted URL string.
    Zero outbound network requests, DNS queries, or socket operations.
    """
    if not raw_url or not isinstance(raw_url, str):
        raw_url = ""

    url = raw_url.strip()
    url_lower = url.lower()

    # Normalize parseable URI
    parseable = url
    if not url_lower.startswith("http://") and not url_lower.startswith("https://") and "://" not in url:
        parseable = "http://" + url

    try:
        parsed = urlparse(parseable)
    except Exception:
        parsed = urlparse("http://malformed-target.local")

    scheme = parsed.scheme.lower() if parsed.scheme else ""
    host = parsed.hostname.lower() if parsed.hostname else ""
    path = parsed.path if parsed.path else ""
    query = parsed.query if parsed.query else ""
    port = parsed.port

    # Length features
    url_length = len(url)
    host_length = len(host)
    path_length = len(path)
    query_length = len(query)

    # Character counts
    dot_count = url.count(".")
    hyphen_count = url.count("-")
    special_char_count = sum(1 for c in url if c in SPECIAL_CHARS)
    digit_count = sum(1 for c in url if c.isdigit())

    # Host & IP classification
    is_ip = 1 if IPV4_PATTERN.match(host) or re.search(r"\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}", url) else 0

    # Subdomain calculation
    subdomain_count = 0
    tld = ""
    if host and not is_ip:
        parts = host.split(".")
        subdomain_count = max(0, len(parts) - 2)
        if len(parts) > 1:
            tld = "." + parts[-1]

    # Protocol analysis
    is_https = 1 if scheme == "https" else 0

    # Query parameters
    query_param_count = len(query.split("&")) if query else 0

    # Evasion patterns
    has_at_symbol = 1 if ("@" in url or (parsed.username is not None)) else 0
    has_percent_encoding = 1 if "%" in url else 0

    # Phishing keyword occurrences
    full_target = f"{host}/{path}?{query}".lower()
    suspicious_keyword_count = sum(1 for kw in KNOWN_KEYWORDS if kw in full_target)

    # TLD abuse check
    has_suspicious_tld = 1 if tld in SUSPICIOUS_TLDS else 0

    # Non-standard web port check
    has_non_standard_port = 1 if (port is not None and port not in (80, 443)) else 0

    return {
        "url_length": int(url_length),
        "host_length": int(host_length),
        "path_length": int(path_length),
        "query_length": int(query_length),
        "dot_count": int(dot_count),
        "subdomain_count": int(subdomain_count),
        "hyphen_count": int(hyphen_count),
        "special_char_count": int(special_char_count),
        "digit_count": int(digit_count),
        "is_ip_address": int(is_ip),
        "is_https": int(is_https),
        "query_param_count": int(query_param_count),
        "has_at_symbol": int(has_at_symbol),
        "has_percent_encoding": int(has_percent_encoding),
        "suspicious_keyword_count": int(suspicious_keyword_count),
        "has_suspicious_tld": int(has_suspicious_tld),
        "has_non_standard_port": int(has_non_standard_port),
    }


def to_feature_vector(features: Dict[str, Any]) -> List[float]:
    """Converts a dictionary of features into an ordered numerical list matching FEATURE_NAMES."""
    return [float(features.get(name, 0.0)) for name in FEATURE_NAMES]
