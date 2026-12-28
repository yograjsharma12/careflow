import { Link, NavLink } from 'react-router';
import { useAuth } from '../auth/AuthContext.jsx';

export default function Layout({ children }) {
  const { user, logout } = useAuth();

  return (
    <>
      <header className="topbar">
        <Link to="/" className="wordmark">CareFlow</Link>
        <nav>
          {user.role === 'COORDINATOR'
            ? <NavLink to="/worklist">Worklist</NavLink>
            : <NavLink to="/my-journey">My journey</NavLink>}
        </nav>
        <span className="who">{user.name}</span>
        <button type="button" className="quiet" onClick={() => logout()}>Log out</button>
      </header>
      <main>{children}</main>
    </>
  );
}
