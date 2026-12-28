import { Link } from 'react-router';

export default function AccessDenied() {
  return (
    <div className="denied">
      <h1>Access denied</h1>
      <p>You are logged in, but this page is not yours to see.</p>
      <Link to="/">Go to your home page</Link>
    </div>
  );
}
