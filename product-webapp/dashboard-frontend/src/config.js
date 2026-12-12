// Single place for the backend address. Everything goes through the API gateway.
export const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:9090';
