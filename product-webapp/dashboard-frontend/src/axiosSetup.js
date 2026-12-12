import axios from "axios";
import { API_BASE_URL } from "./config";

// Every request to the API gets the *current* token (read at request time, so it works right after login)
// and never sends cookies (the gateway authenticates with the Bearer token only).
axios.interceptors.request.use((request) => {
  if (request.url && request.url.startsWith(API_BASE_URL)) {
    const token = localStorage.getItem("token");
    if (token) {
      request.headers = request.headers || {};
      request.headers.Authorization = `Bearer ${token}`;
    }
    request.withCredentials = false;
  }
  return request;
});
