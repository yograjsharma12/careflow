// The only file that talks to the backend. It adds the token to every call.
const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

async function send(method, path, { token, body } = {}) {
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body) headers['Content-Type'] = 'application/json';

  let response;
  try {
    response = await fetch(BASE_URL + path, { method, headers, body: body && JSON.stringify(body) });
  } catch {
    throw new ApiError(0, 'CareFlow cannot reach the server. Check that the gateway is running.');
  }

  const text = await response.text();
  if (!response.ok) {
    throw new ApiError(response.status, readMessage(text, response.status));
  }
  return text ? JSON.parse(text) : null;
}

function readMessage(text, status) {
  try {
    const { detail } = JSON.parse(text);
    if (detail) return detail;
  } catch {
    // The answer was not JSON. Use the message below.
  }
  if (status === 503) return 'A service is still starting. Wait a few seconds and try again.';
  return 'Something went wrong on the server. Try again.';
}

export function login(email, password) {
  return send('POST', '/api/auth/login', { body: { email, password } });
}

/** Every call a logged-in user can make. */
export function createApi(token) {
  const get = (path) => send('GET', path, { token });
  const post = (path, body) => send('POST', path, { token, body });
  const patch = (path, body) => send('PATCH', path, { token, body });

  return {
    patients: () => get('/api/patients'),
    patient: (id) => get(`/api/patients/${id}`),
    timeline: (id) => get(`/api/patients/${id}/timeline`),
    gaps: (id) => get(`/api/patients/${id}/gaps`),
    myJourney: () => get('/api/me/journey'),
    tasks: () => get('/api/tasks'),
    takeTask: (id) => patch(`/api/tasks/${id}/assign`),
    runRules: () => post('/api/rules/run'),
    changeEventStatus: (id, status) => patch(`/api/events/${id}`, { status }),
    addEvent: (patientId, event) => post(`/api/patients/${patientId}/events`, event),
    brief: (patientId) => post(`/api/patients/${patientId}/brief`),
    closeGap: (id, reason) => post(`/api/gaps/${id}/close`, { reason }),
  };
}
