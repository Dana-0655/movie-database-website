// ============================================================
// API Configuration - MovieUniverse
// Auto-detects: localhost for local dev, /api for cloud deployment
// Since Spring Boot serves BOTH frontend + backend together,
// the API is always on the same origin when deployed.
// ============================================================

const API_BASE_URL = (() => {
  const hostname = window.location.hostname;
  // Local development
  if (hostname === 'localhost' || hostname === '127.0.0.1') {
    return 'http://localhost:8081/api';
  }
  // Deployed on Render (same origin — frontend + backend in one JAR)
  return '/api';
})();

