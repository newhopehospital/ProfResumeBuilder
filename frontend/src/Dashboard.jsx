import { useState, useEffect } from "react";
import { authFetch, clearAuth } from "./auth";

const D = {
  bg:"#0A0A0F", surface:"#111118", surfaceHi:"#16161F",
  border:"#1E1E2E", borderHi:"#2E2E4E",
  gold:"#F5A623", goldDim:"#C4841C", goldGlow:"rgba(245,166,35,0.12)",
  text:"#F0EFE9", muted:"#6B6B7B", faint:"#3A3A4A",
  blue:"#4F6EF7", success:"#00D48A", successDim:"rgba(0,212,138,0.12)",
  danger:"#FF4D6A", dangerDim:"rgba(255,77,106,0.12)",
};

const fmt = (iso) => {
  if (!iso) return "";
  return new Date(iso).toLocaleDateString("en-US", { day:"numeric", month:"short", year:"numeric" });
};

const completeness = (r) => {
  let score = 0;
  if (r.personalInfo?.fullName) score++;
  if (r.experiences?.length > 0) score++;
  if (r.educations?.length > 0) score++;
  if (r.skills?.length > 0) score++;
  if (r.signature?.signatoryName || r.signature?.imageData) score++;
  return Math.round((score / 5) * 100);
};

const TEMPLATE_LABELS = {
  modern:"Modern", executive:"Executive", creative:"Creative",
  minimal:"Minimal", ats:"ATS Safe",
};

export default function Dashboard({ user, onEdit, onLogout, onOpenAI }) {
  const [resumes,   setResumes]   = useState([]);
  const [loading,   setLoading]   = useState(true);
  const [creating,  setCreating]  = useState(false);
  const [deleting,  setDeleting]  = useState(null);
  const [newTitle,  setNewTitle]  = useState("");
  const [showNew,   setShowNew]   = useState(false);
  const [error,     setError]     = useState("");

  useEffect(() => { fetchResumes(); }, []);

  const fetchResumes = async () => {
    setLoading(true);
    try {
      const res = await authFetch("/api/resumes");
      if (!res.ok) {
        if (res.status === 401 || res.status === 403) {
          clearAuth();
          onLogout();
          return;
        }
        const text = await res.text().catch(() => "");
        throw new Error(text || "Failed to load resumes.");
      }

      const data = await res.json().catch(() => []);
      setResumes(Array.isArray(data) ? data : []);
      if (!Array.isArray(data)) {
        setError("Unexpected response from the server.");
      }
    } catch (e) {
      setResumes([]);
      setError(e.message || "Failed to load resumes.");
    } finally { setLoading(false); }
  };

  const createResume = async () => {
    if (!newTitle.trim()) return;
    setCreating(true);
    try {
      const res  = await authFetch("/api/resumes", {
        method: "POST", body: JSON.stringify({ title: newTitle.trim() }),
      });
      if (!res.ok) {
        const text = await res.text().catch(() => "");
        throw new Error(text || "Failed to create resume.");
      }
      const data = await res.json().catch(() => null);
      if (!data) throw new Error("The server returned an unexpected response.");
      setShowNew(false); setNewTitle("");
      onEdit(data);
    } catch (e) { setError(e.message || "Failed to create resume."); }
    finally { setCreating(false); }
  };

  const deleteResume = async (id) => {
    setDeleting(id);
    try {
      await authFetch(`/api/resumes/${id}`, { method: "DELETE" });
      setResumes(r => r.filter(x => x.id !== id));
    } catch { setError("Failed to delete resume."); }
    finally { setDeleting(null); }
  };

  const downloadPdf = async (r) => {
    try {
      const res = await authFetch(`/api/resumes/${r.id}/pdf`);
      if (!res.ok) throw new Error("PDF failed");
      const blob = await res.blob();
      const url  = URL.createObjectURL(blob);
      const a    = document.createElement("a");
      a.href = url; a.download = `${r.title.replace(/\s+/g,"-")}.pdf`; a.click();
      URL.revokeObjectURL(url);
    } catch { setError("Failed to generate PDF."); }
  };

  const handleLogout = () => { clearAuth(); onLogout(); };

  return (
    <div style={{ minHeight:"100vh", background:D.bg, color:D.text }}>
      <style>{`
        @keyframes fadeUp { from{opacity:0;transform:translateY(16px)} to{opacity:1;transform:translateY(0)} }
        @keyframes spin    { to{transform:rotate(360deg)} }
        .fade { animation: fadeUp 0.4s cubic-bezier(0.16,1,0.3,1) forwards; }
        .card { background:${D.surface}; border:1.5px solid ${D.border}; border-radius:16px; transition:all 0.3s; }
        .card:hover { border-color:${D.borderHi}; box-shadow:0 8px 32px rgba(0,0,0,0.4); transform:translateY(-3px); }
        .action-btn { background:transparent; border:none; cursor:pointer; font-family:'Inter',sans-serif; transition:all 0.2s; border-radius:8px; }
      `}</style>

      {/* Header */}
      <header style={{ borderBottom:`1px solid ${D.border}`, padding:"16px 40px", display:"flex", alignItems:"center", justifyContent:"space-between", background:"rgba(8,8,16,0.9)", backdropFilter:"blur(16px)", position:"sticky", top:0, zIndex:100 }}>
        <div style={{ display:"flex", alignItems:"center", gap:12 }}>
          <div style={{ width:36, height:36, borderRadius:10, background:`linear-gradient(135deg,${D.gold},${D.goldDim})`, display:"flex", alignItems:"center", justifyContent:"center", fontSize:16 }}>📄</div>
          <div>
            <h1 style={{ fontFamily:"'Playfair Display',serif", fontSize:17, fontWeight:700, color:D.text, lineHeight:1.1 }}>ProfResume</h1>
            <p style={{ fontSize:9, color:D.gold, letterSpacing:".1em", textTransform:"uppercase", fontWeight:700 }}>Builder</p>
          </div>
        </div>
        <div style={{ display:"flex", alignItems:"center", gap:12 }}>
          <div style={{ textAlign:"right" }}>
            <p style={{ fontSize:13, fontWeight:600, color:D.text }}>{user.name}</p>
            <p style={{ fontSize:11, color:D.muted }}>{user.email}</p>
          </div>
          <div style={{ width:38, height:38, borderRadius:"50%", background:D.goldGlow, border:`2px solid ${D.gold}44`, display:"flex", alignItems:"center", justifyContent:"center", fontSize:14, fontWeight:700, color:D.gold }}>
            {user.name?.charAt(0).toUpperCase()}
          </div>
          <button onClick={()=>onOpenAI?.()} style={{ padding:"8px 12px", background:"transparent", border:`1.5px solid ${D.border}`, borderRadius:9, color:D.muted, fontSize:12, fontWeight:500, cursor:"pointer", transition:"all 0.2s" }}
            onMouseEnter={e=>{ e.currentTarget.style.borderColor=D.blue; e.currentTarget.style.color=D.blue; }}
            onMouseLeave={e=>{ e.currentTarget.style.borderColor=D.border; e.currentTarget.style.color=D.muted; }}>
            AI Assistant
          </button>
          <button onClick={handleLogout} style={{ padding:"8px 16px", background:"transparent", border:`1.5px solid ${D.border}`, borderRadius:9, color:D.muted, fontSize:12, fontWeight:500, cursor:"pointer", transition:"all 0.2s" }}
            onMouseEnter={e=>{ e.target.style.borderColor=D.danger; e.target.style.color=D.danger; }}
            onMouseLeave={e=>{ e.target.style.borderColor=D.border; e.target.style.color=D.muted; }}>
            Sign Out
          </button>
        </div>
      </header>

      <main style={{ maxWidth:1100, margin:"0 auto", padding:"40px 24px" }}>

        {/* Welcome + stats */}
        <div className="fade" style={{ marginBottom:40 }}>
          <h2 style={{ fontFamily:"'Playfair Display',serif", fontSize:28, fontWeight:700, color:D.text, marginBottom:6 }}>
            Welcome back, {user.name?.split(" ")[0]} 👋
          </h2>
          <p style={{ fontSize:14, color:D.muted }}>
            {resumes.length === 0 ? "Create your first professional resume to get started." : `You have ${resumes.length} resume${resumes.length>1?"s":""}.`}
          </p>
        </div>

        {/* Error */}
        {error && (
          <div style={{ padding:"12px 16px", background:D.dangerDim, border:`1px solid ${D.danger}44`, borderRadius:10, marginBottom:24, fontSize:13, color:D.danger, display:"flex", justifyContent:"space-between" }}>
            ⚠ {error}
            <button onClick={()=>setError("")} style={{ background:"none", border:"none", color:D.danger, cursor:"pointer", fontSize:16 }}>✕</button>
          </div>
        )}

        {/* New Resume button / form */}
        <div style={{ marginBottom:32 }}>
          {!showNew ? (
            <button onClick={()=>setShowNew(true)} style={{
              padding:"13px 28px", background:`linear-gradient(135deg,${D.gold},${D.goldDim})`,
              color:"#0A0A0F", border:"none", borderRadius:12, fontWeight:700,
              fontSize:14, cursor:"pointer", fontFamily:"'Inter',sans-serif",
              boxShadow:`0 4px 16px ${D.goldGlow}`, transition:"all 0.25s",
              display:"inline-flex", alignItems:"center", gap:8,
            }}
              onMouseEnter={e=>{ e.currentTarget.style.transform="translateY(-2px)"; e.currentTarget.style.boxShadow="0 8px 24px rgba(245,166,35,0.4)"; }}
              onMouseLeave={e=>{ e.currentTarget.style.transform=""; e.currentTarget.style.boxShadow=`0 4px 16px ${D.goldGlow}`; }}>
              + New Resume
            </button>
          ) : (
            <div className="card fade" style={{ padding:24, maxWidth:440 }}>
              <p style={{ fontSize:13, fontWeight:700, color:D.text, marginBottom:14 }}>Name your resume</p>
              <div style={{ display:"flex", gap:10 }}>
                <input autoFocus value={newTitle} onChange={e=>setNewTitle(e.target.value)}
                  onKeyDown={e=>{ if(e.key==="Enter") createResume(); if(e.key==="Escape") setShowNew(false); }}
                  placeholder="e.g. Software Engineer Resume"
                  style={{ flex:1, padding:"11px 14px", background:D.bg, border:`1.5px solid ${D.border}`, borderRadius:10, color:D.text, fontSize:13, outline:"none", fontFamily:"'Inter',sans-serif" }}
                  onFocus={e=>e.target.style.borderColor=D.gold} onBlur={e=>e.target.style.borderColor=D.border}/>
                <button onClick={createResume} disabled={creating||!newTitle.trim()} style={{
                  padding:"11px 20px", background:`linear-gradient(135deg,${D.gold},${D.goldDim})`,
                  color:"#0A0A0F", border:"none", borderRadius:10, fontWeight:700,
                  fontSize:13, cursor:"pointer", fontFamily:"'Inter',sans-serif", opacity:newTitle.trim()?1:0.5,
                }}>
                  {creating ? "..." : "Create"}
                </button>
                <button onClick={()=>{ setShowNew(false); setNewTitle(""); }} style={{ padding:"11px 14px", background:"transparent", border:`1.5px solid ${D.border}`, borderRadius:10, color:D.muted, fontSize:13, cursor:"pointer", fontFamily:"'Inter',sans-serif" }}>
                  Cancel
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Resume grid */}
        {loading ? (
          <div style={{ textAlign:"center", padding:"80px 0" }}>
            <div style={{ width:32, height:32, border:`3px solid ${D.border}`, borderTopColor:D.gold, borderRadius:"50%", animation:"spin 0.7s linear infinite", margin:"0 auto 16px" }}/>
            <p style={{ color:D.muted, fontSize:13 }}>Loading your resumes...</p>
          </div>
        ) : resumes.length === 0 ? (
          <div style={{ textAlign:"center", padding:"80px 24px", border:`2px dashed ${D.border}`, borderRadius:20 }}>
            <div style={{ fontSize:48, marginBottom:16, opacity:0.5 }}>📄</div>
            <p style={{ fontSize:16, fontWeight:600, color:D.muted, marginBottom:6 }}>No resumes yet</p>
            <p style={{ fontSize:13, color:D.faint }}>Click "New Resume" to build your first one</p>
          </div>
        ) : (
          <div style={{ display:"grid", gridTemplateColumns:"repeat(auto-fill, minmax(320px,1fr))", gap:20 }}>
            {resumes.map((r, i) => {
              const pct = completeness(r);
              return (
                <div key={r.id} className="card fade" style={{ padding:24, animationDelay:`${i*0.06}s`, cursor:"pointer" }}
                  onClick={()=>onEdit(r)}>

                  {/* Title + template badge */}
                  <div style={{ display:"flex", justifyContent:"space-between", alignItems:"flex-start", marginBottom:16 }}>
                    <div>
                      <h3 style={{ fontSize:16, fontWeight:700, color:D.text, marginBottom:4, lineHeight:1.3 }}>{r.title}</h3>
                      {r.personalInfo?.fullName && <p style={{ fontSize:12, color:D.muted }}>{r.personalInfo.fullName}</p>}
                    </div>
                    <span style={{ fontSize:10, fontWeight:700, padding:"3px 10px", borderRadius:99, background:D.goldGlow, color:D.gold, whiteSpace:"nowrap", flexShrink:0, marginLeft:10 }}>
                      {TEMPLATE_LABELS[r.settings?.templateId] || "Modern"}
                    </span>
                  </div>

                  {/* Completeness bar */}
                  <div style={{ marginBottom:14 }}>
                    <div style={{ display:"flex", justifyContent:"space-between", marginBottom:5 }}>
                      <span style={{ fontSize:11, color:D.muted }}>Completeness</span>
                      <span style={{ fontSize:11, fontWeight:700, color: pct===100?D.success:D.gold }}>{pct}%</span>
                    </div>
                    <div style={{ height:4, background:D.border, borderRadius:2, overflow:"hidden" }}>
                      <div style={{ height:"100%", width:`${pct}%`, background:`linear-gradient(90deg,${D.gold},${D.goldDim})`, borderRadius:2, transition:"width 0.6s cubic-bezier(0.4,0,0.2,1)" }}/>
                    </div>
                  </div>

                  {/* Updated date */}
                  <p style={{ fontSize:11, color:D.faint, marginBottom:18 }}>
                    Updated {fmt(r.updatedAt)}
                  </p>

                  {/* Action buttons */}
                  <div style={{ display:"flex", gap:8 }} onClick={e=>e.stopPropagation()}>
                    <button className="action-btn" onClick={()=>onEdit(r)} style={{ flex:1, padding:"9px 0", background:D.goldGlow, color:D.gold, fontSize:12, fontWeight:600, border:`1px solid ${D.gold}44` }}>
                      ✏️ Edit
                    </button>
                    <button className="action-btn" onClick={()=>downloadPdf(r)} style={{ flex:1, padding:"9px 0", background:"rgba(79,110,247,0.1)", color:D.blue, fontSize:12, fontWeight:600, border:`1px solid ${D.blue}44` }}>
                      ⬇ PDF
                    </button>
                    <button className="action-btn" onClick={()=>{ if(window.confirm(`Delete "${r.title}"?`)) deleteResume(r.id); }}
                      disabled={deleting===r.id}
                      style={{ padding:"9px 14px", background:D.dangerDim, color:D.danger, fontSize:12, fontWeight:600, border:`1px solid ${D.danger}44` }}>
                      {deleting===r.id ? "..." : "✕"}
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </main>
    </div>
  );
}
