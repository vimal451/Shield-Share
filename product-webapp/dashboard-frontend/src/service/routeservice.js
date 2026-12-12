import axios from "axios";
import { API_BASE_URL } from '../config';

// Built per request so a token obtained after page load (i.e. after login) is always used.
const config = () => ({
  headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
});

const errorText = (error) =>
  (error.response && error.response.data && (error.response.data.message || error.response.data)) || error.message;

const call = async (fn) => {
  try {
    const response = await fn();
    return response.data;
  } catch (error) {
    console.log(error);
    return undefined;
  }
};

const routeservice = {
  startRoute: (routeId) => call(() => axios.get(`${API_BASE_URL}/api/v1/routecontroller/start/${routeId}`, config())),
  stopRoute: (routeId) => call(() => axios.get(`${API_BASE_URL}/api/v1/routecontroller/stop/${routeId}`, config())),
  restartRoute: (routeId) => call(() => axios.get(`${API_BASE_URL}/api/v1/routecontroller/restart/${routeId}`, config())),
  getRouteById: (routeId) => call(() => axios.get(`${API_BASE_URL}/api/v1/route/${routeId}`, config())),
  editRoute: (route, routeId) => call(() => axios.put(`${API_BASE_URL}/api/v1/route/${routeId}`, route, config())),
  deleteRoute: (routeId) => call(() => axios.delete(`${API_BASE_URL}/api/v1/route/${routeId}`, config())),

  addRoute: async (route) => {
    try {
      await axios.post(`${API_BASE_URL}/api/v1/route/`, route, config());
    } catch (error) {
      console.log(error);
      alert(errorText(error));
    }
  },

  getRoutes: async () => {
    try {
      const result = await axios.get(`${API_BASE_URL}/api/v1/route/`, config());
      return result.data.map(({ routeId, createdBy, updatedAt, remoteDirectory, remoteUsername, status, createdAt }) => ({
        channelId: routeId,
        createdBy,
        updatedAt,
        destination: `${remoteUsername}/${remoteDirectory}`,
        createdAt,
        status,
      }));
    } catch (error) {
      console.log(errorText(error));
      return [];
    }
  },
};

export default routeservice;
