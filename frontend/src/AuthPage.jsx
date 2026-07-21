import { useState, useEffect, useRef } from "react";
import { storeAuth } from "./auth";

// ─── Tokens ───────────────────────────────────────────────
const D = {
  bg:"#0A0A0F", surface:"#111118", border:"#1E1E2E",
  gold:"#F5A623", goldDim:"#C4841C", goldGlow:"rgba(245,166,35,0.12)",
  text:"#F0EFE9", muted:"#6B6B7B", faint:"#3A3A4A",
  danger:"#FF4D6A", dangerDim:"rgba(255,77,106,0.12)",
  success:"#00D48A",
};

const s = {
  input: {
    width:"100%", padding:"13px 16px",
    background:"#0A0A0F", border:"1.5px solid #1E1E2E",
    borderRadius:12, color:"#F0EFE9", fontSize:14,
    outline:"none", fontFamily:"'Inter',sans-serif",
    transition:"all 0.25s",
  },
  label: {
    display:"block", fontSize:11, fontWeight:700,
    letterSpacing:".08em", textTransform:"uppercase",
    color:"#6B6B7B", marginBottom:8,
  },
  btn: {
    width:"100%", padding:"13px 24px",
    background:`linear-gradient(135deg,#F5A623,#C4841C)`,
    color:"#0A0A0F", border:"none", borderRadius:12,
    fontWeight:700, fontSize:15, cursor:"pointer",
    fontFamily:"'Inter',sans-serif", transition:"all 0.25s",
  },
};

// ─── Google Sign-In Button ─────────────────────────────────
const GoogleBtn = ({ onCredential }) => {
  const ref = useRef(null);
  const clientId = (import.meta.env.VITE_GOOGLE_CLIENT_ID || "").trim();
  const isRealClientId = clientId && !clientId.startsWith("your-google-client-id");

  useEffect(() => {
    if (!isRealClientId) return;

    let mounted = true;
    const initializeGoogle = () => {
      if (!mounted || !window.google || !ref.current || !window.google.accounts?.id) {
        if (mounted) window.setTimeout(initializeGoogle, 150);
        return;
      }

      if (!window.google.__prbInitialized) {
        window.google.accounts.id.initialize({
          client_id: clientId,
          callback: (res) => onCredential(res.credential),
        });
        window.google.__prbInitialized = true;
      }

      window.google.accounts.id.renderButton(ref.current, {
        theme: "filled_black",
        size: "large",
        shape: "pill",
        width: 320,
        text: "continue_with",
      });
    };

    initializeGoogle();
    return () => {
      mounted = false;
    };
  }, [clientId, isRealClientId, onCredential]);

  if (!isRealClientId) return null;

  return (
    <div ref={ref} style={{ display:"flex", justifyContent:"center", marginBottom:16 }}/>
  );
};

// ─── Auth Page ─────────────────────────────────────────────
export default function AuthPage({ onAuth }) {
  const [mode,    setMode]    = useState("login"); // login | register
  const [name,    setName]    = useState("");
  const [email,   setEmail]   = useState("");
  const [pass,    setPass]    = useState("");
  const [loading, setLoading] = useState(false);
  const [error,   setError]   = useState("");

  const clientId = (import.meta.env.VITE_GOOGLE_CLIENT_ID || "").trim();
  const isRealClientId = clientId && !clientId.startsWith("your-google-client-id");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setLoading(true);
    try {
      const endpoint = mode === "login" ? "/api/auth/login" : "/api/auth/register";
      const body     = mode === "login" ? { email, password: pass } : { name, email, password: pass };
      const res = await fetch(endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Something went wrong.");
      storeAuth(data.token, { id: data.userId, name: data.name, email: data.email, provider: data.provider });
      onAuth({ id: data.userId, name: data.name, email: data.email, provider: data.provider });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleGoogle = async (credential) => {
    setError(""); setLoading(true);
    try {
      const res = await fetch("/api/auth/google", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ credential }),
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Google sign-in failed.");
      storeAuth(data.token, { id: data.userId, name: data.name, email: data.email, provider: data.provider });
      onAuth({ id: data.userId, name: data.name, email: data.email, provider: data.provider });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleGoogleDemo = async () => {
    setError(""); setLoading(true);
    try {
      const res = await fetch("/api/auth/demo", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Google demo sign-in failed.");
      storeAuth(data.token, { id: data.userId, name: data.name, email: data.email, provider: data.provider });
      onAuth({ id: data.userId, name: data.name, email: data.email, provider: data.provider });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight:"100vh", background:D.bg, display:"flex", alignItems:"center", justifyContent:"center", padding:24 }}>
      <style>{`
        @keyframes fadeUp { from{opacity:0;transform:translateY(20px)} to{opacity:1;transform:translateY(0)} }
        .auth-card { animation: fadeUp 0.45s cubic-bezier(0.16,1,0.3,1) forwards; }
        .auth-input:focus { border-color:#F5A623 !important; box-shadow: 0 0 0 3px rgba(245,166,35,0.12) !important; }
        .auth-btn:hover { transform:translateY(-2px); box-shadow:0 8px 24px rgba(245,166,35,0.35) !important; }
        .auth-btn:active { transform:translateY(0); }
        .tab-btn { background:transparent; border:none; cursor:pointer; font-family:'Inter',sans-serif; transition:all 0.2s; }
        .divider-line { flex:1; height:1px; background:#1E1E2E; }
      `}</style>

      <div className="auth-card" style={{ width:"100%", maxWidth:420 }}>

        {/* Logo */}
        <div style={{ textAlign:"center", marginBottom:36 }}>
          <div style={{ width:56, height:56, borderRadius:16, background:`linear-gradient(135deg,${D.gold},${D.goldDim})`, display:"inline-flex", alignItems:"center", justifyContent:"center", fontSize:24, marginBottom:16, boxShadow:`0 8px 24px ${D.goldGlow}` }}>
            📄
          </div>
          <h1 style={{ fontFamily:"'Playfair Display',serif", fontSize:26, fontWeight:700, color:D.text, marginBottom:6 }}>
            ProfResumeBuilder
          </h1>
          <p style={{ fontSize:13, color:D.muted }}>Build your professional resume in minutes</p>
        </div>

        {/* Card */}
        <div style={{ background:D.surface, border:`1.5px solid ${D.border}`, borderRadius:20, padding:32 }}>

          {/* Tab switcher */}
          <div style={{ display:"flex", marginBottom:28, background:D.bg, borderRadius:12, padding:4, gap:4 }}>
            {[["login","Sign In"],["register","Create Account"]].map(([m,lbl])=>(
              <button key={m} className="tab-btn" onClick={()=>{ setMode(m); setError(""); }}
                style={{ flex:1, padding:"10px 0", borderRadius:9, fontSize:13, fontWeight:500,
                  background:mode===m?D.surface:"transparent",
                  color:mode===m?D.text:D.muted,
                  boxShadow:mode===m?"0 2px 8px rgba(0,0,0,0.4)":"none",
                }}>{lbl}</button>
            ))}
          </div>

          {/* Google Sign-In */}
          {isRealClientId ? (
            <GoogleBtn onCredential={handleGoogle} />
          ) : (
            <button type="button" onClick={handleGoogleDemo} style={{ width:"100%", padding:"13px 24px", marginBottom:16, background:"#fff", border:"1px solid #dcdcdc", borderRadius:12, display:"flex", alignItems:"center", justifyContent:"center", gap:10, cursor:"pointer", fontWeight:700, color:"#202124" }}>
              <img src="https://www.gstatic.com/firebasejs/ui/2.0.0/images/auth/google.svg" alt="Google" style={{ width:18, height:18 }} />
              Continue with Google
            </button>
          )}
          {!isRealClientId && (
            <p style={{ marginTop:8, fontSize:12, color:D.faint, textAlign:"center" }}>
              Google sign-in is not configured locally. Use the button above for a demo login.
            </p>
          )}

          {/* Divider */}
          <div style={{ display:"flex", alignItems:"center", gap:12, marginBottom:20 }}>
            <div className="divider-line"/>
            <span style={{ fontSize:11, color:D.faint, whiteSpace:"nowrap" }}>or continue with email</span>
            <div className="divider-line"/>
          </div>

          {/* Form */}
          <form onSubmit={handleSubmit}>
            {mode === "register" && (
              <div style={{ marginBottom:18 }}>
                <label style={s.label}>Full Name *</label>
                <input style={s.input} className="auth-input" placeholder="Lyon Johnson"
                  value={name} onChange={e=>setName(e.target.value)} required/>
              </div>
            )}

            <div style={{ marginBottom:18 }}>
              <label style={s.label}>Email Address *</label>
              <input type="email" style={s.input} className="auth-input" placeholder="you@example.com"
                value={email} onChange={e=>setEmail(e.target.value)} required/>
            </div>

            <div style={{ marginBottom:24 }}>
              <label style={s.label}>Password *</label>
              <input type="password" style={s.input} className="auth-input"
                placeholder={mode==="register"?"Min 8 characters":"Your password"}
                value={pass} onChange={e=>setPass(e.target.value)}
                minLength={mode==="register"?8:1} required/>
            </div>

            {/* Error */}
            {error && (
              <div style={{ padding:"11px 14px", background:D.dangerDim, border:`1px solid ${D.danger}44`, borderRadius:10, marginBottom:18, fontSize:13, color:D.danger }}>
                ⚠ {error}
              </div>
            )}

            <button type="submit" style={s.btn} className="auth-btn" disabled={loading}>
              {loading
                ? <span style={{ display:"flex", alignItems:"center", justifyContent:"center", gap:8 }}>
                    <span style={{ width:16, height:16, border:"2.5px solid #0A0A0F", borderTopColor:"transparent", borderRadius:"50%", display:"inline-block", animation:"spin 0.7s linear infinite" }}/>
                    {mode==="login"?"Signing in...":"Creating account..."}
                  </span>
                : mode==="login" ? "Sign In →" : "Create Account →"
              }
            </button>
          </form>
        </div>

        <p style={{ textAlign:"center", fontSize:12, color:D.faint, marginTop:20, lineHeight:1.8 }}>
          By continuing you agree to our Terms of Service
        </p>
      </div>

      <style>{`@keyframes spin { to{transform:rotate(360deg)} }`}</style>
    </div>
  );
}
