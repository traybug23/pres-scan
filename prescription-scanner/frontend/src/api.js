const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081';

export async function scanPrescription(file) {
  const body = new FormData();
  body.append('image', file);

  let response;
  try {
    response = await fetch(`${API_URL}/upload`, { method: 'POST', body });
  } catch {
    throw new Error('Could not reach the server. Check that the backend is running, then try again.');
  }

  let data;
  try {
    data = JSON.parse(await response.text());
  } catch {
    throw new Error('The server sent a reply that could not be read. Try again.');
  }

  // The backend can report an error with status 200, so check both.
  if (!response.ok || !data || data.error) {
    console.error('Scan failed:', response.status, data);
    throw new Error('The prescription could not be read. Try again in a moment.');
  }
  return data;
}