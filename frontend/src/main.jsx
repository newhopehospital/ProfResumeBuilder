import React, { useState } from "react";
import ReactDOM from "react-dom/client";
import AuthPage from "./AuthPage";
import Dashboard from "./Dashboard";
import App from "./App";
import AiHelper from "./AiHelper";
import { getToken, getStoredUser, clearAuth, authFetch } from "./auth";

// ─── Root router — Auth → Dashboard → Builder ─────────────
function Root() {
  const storedUser = getStoredUser();
  const storedToken = getToken();
  const [user, setUser] = useState(storedUser);
  const [page, setPage] = useState(storedUser && storedToken ? "dashboard" : "auth");
  const [resume, setResume] = useState(null);

  // Called after successful login/register
  const handleAuth = (u) => {
    setUser(u);
    setPage("dashboard");
  };

  // Called when user clicks Edit on a resume card
  const handleEdit = (r) => {
    setResume(r);
    setPage("builder");
  };

  // Called when user clicks ← Back in the builder
  const handleBack = () => {
    setResume(null);
    setPage("dashboard");
  };

  // Called when user signs out
  const handleLogout = () => {
    clearAuth();
    setUser(null);
    setResume(null);
    setPage("auth");
  };

  const openAi = () => setPage("ai");

  if (page === "auth")      return <AuthPage onAuth={handleAuth}/>;
  if (page === "dashboard") return <Dashboard user={user} onEdit={handleEdit} onLogout={handleLogout} onOpenAI={openAi}/>;
  if (page === "builder")   return <App initialResume={resume} user={user} onBack={handleBack}/>;
  if (page === "ai")        return <AiHelper onBack={() => setPage("dashboard")} user={user}/>;

  return null;
}

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode><Root /></React.StrictMode>
);
