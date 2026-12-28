import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router';
import { useAuth } from '../auth/AuthContext.jsx';

/** Handles the two answers every page treats the same way. Returns the message for anything else. */
export function useErrorHandler() {
  const { logout } = useAuth();
  const navigate = useNavigate();

  return useCallback(
    (error) => {
      if (error.status === 401) {
        logout('Your session has ended. Log in again.');
        return '';
      }
      if (error.status === 403) {
        navigate('/access-denied', { replace: true });
        return '';
      }
      return error.message;
    },
    [logout, navigate],
  );
}

/**
 * Loads data for a page. The old data stays on screen while reload() runs,
 * so the page does not flash. "load" must be wrapped in useCallback.
 */
export function useLoad(load) {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const handleError = useErrorHandler();

  const latest = useRef(0);

  const reload = useCallback(async () => {
    const request = ++latest.current;
    try {
      const result = await load();
      if (request !== latest.current) return; // a newer request replaced this one
      setData(result);
      setError('');
    } catch (problem) {
      if (request !== latest.current) return;
      setError(handleError(problem));
    }
  }, [load, handleError]);

  useEffect(() => {
    reload();
    // When the page closes, ignore any answer that is still on its way.
    return () => { latest.current++; };
  }, [reload]);

  return { data, error, reload };
}
