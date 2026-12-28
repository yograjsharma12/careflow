import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

export default defineConfig({
  plugins: [react()],
  // The gateway accepts browser calls from this address only, so the port must not change.
  server: { port: 5173, strictPort: true },
});
