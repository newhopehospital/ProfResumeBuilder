import React, { useState } from 'react';
import { improveBullet, generateSummary, extractKeywords } from './aiUtils';

const SAMPLE_TEXT = 'Led a 5-person support team, reduced response time by 25%, and improved customer satisfaction scores to 94%.';

function fallbackImprove(text) {
  const cleaned = (text || '').trim();
  if (!cleaned) return 'Example: Boosted team efficiency and customer satisfaction by leading process improvements and measurable delivery initiatives.';
  if (/improve|increase|reduce|launch|build|lead|manage/i.test(cleaned)) {
    return `Delivered measurable impact by ${cleaned.toLowerCase()}`;
  }
  return `Strengthened performance by ${cleaned.toLowerCase()}`;
}

function fallbackSummary(text) {
  const cleaned = (text || '').trim();
  if (!cleaned) return 'A results-driven professional with a strong track record in execution, cross-functional collaboration, and measurable impact.';
  return `A results-oriented professional known for turning ${cleaned.toLowerCase()} into clear business outcomes.`;
}

function fallbackKeywords(text) {
  const cleaned = (text || '').trim();
  if (!cleaned) return 'Leadership, strategy, execution, collaboration, problem-solving';
  const words = cleaned.toLowerCase().match(/[a-z]{3,}/g) || [];
  const unique = [...new Set(words.filter(w => !['the','and','with','that','from','your','this','have','were','will','into','lead','team'].includes(w)))];
  return unique.slice(0, 8).join(', ');
}

export default function AiHelper({ onBack, user }) {
  const [input, setInput] = useState('');
  const [output, setOutput] = useState('');
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState('Ready to polish your resume content.');

  async function runAction(action, fallback) {
    if (!input.trim()) {
      setStatus('Add a bullet, summary, or experience text first.');
      setOutput('');
      return;
    }

    setLoading(true);
    setStatus('Generating a polished suggestion...');
    try {
      const response = await action(input);
      const result = response?.result?.trim();
      if (result) {
        setOutput(result);
        setStatus('Suggestion ready.');
      } else {
        setOutput(fallback(input));
        setStatus('Used a built-in fallback suggestion.');
      }
    } catch (error) {
      setOutput(fallback(input));
      setStatus('Used a built-in fallback suggestion.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div style={{ minHeight:'100vh', background:'#0A0A0F', color:'#F0EFE9', padding:'24px' }}>
      <div style={{ maxWidth:900, margin:'0 auto', background:'#111118', border:'1px solid #1E1E2E', borderRadius:20, padding:24, boxShadow:'0 16px 50px rgba(0,0,0,0.3)' }}>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:16 }}>
          <div>
            <p style={{ margin:0, color:'#F5A623', fontSize:12, letterSpacing:'0.2em', textTransform:'uppercase', fontWeight:700 }}>AI Assistant</p>
            <h2 style={{ margin:'4px 0 0', fontSize:24 }}>Make your resume stronger in seconds</h2>
          </div>
          <button onClick={onBack} style={{ background:'transparent', border:'1px solid #2E2E4E', color:'#F0EFE9', borderRadius:999, padding:'10px 14px', cursor:'pointer' }}>← Back</button>
        </div>

        <p style={{ color:'#6B6B7B', marginBottom:18, lineHeight:1.6 }}>
          {user?.name ? `Hi ${user.name.split(' ')[0]}, paste a bullet or resume section and get an instant rewrite, summary, or ATS keyword list.` : 'Paste a bullet or resume section and get an instant rewrite, summary, or ATS keyword list.'}
        </p>

        <div style={{ display:'flex', gap:10, flexWrap:'wrap', marginBottom:16 }}>
          <button onClick={() => setInput(SAMPLE_TEXT)} style={{ background:'rgba(245,166,35,0.12)', border:'1px solid #F5A623', color:'#F5A623', borderRadius:999, padding:'8px 12px', cursor:'pointer' }}>Try example</button>
          <button onClick={() => setInput('')} style={{ background:'transparent', border:'1px solid #2E2E4E', color:'#F0EFE9', borderRadius:999, padding:'8px 12px', cursor:'pointer' }}>Clear</button>
        </div>

        <textarea
          value={input}
          onChange={(e) => setInput(e.target.value)}
          rows={8}
          placeholder="Paste a bullet, summary, or resume section here..."
          style={{ width:'100%', borderRadius:14, border:'1px solid #2E2E4E', padding:'14px 16px', background:'#0A0A0F', color:'#F0EFE9', fontSize:14, resize:'vertical' }}
        />

        <div style={{ display:'flex', gap:10, flexWrap:'wrap', marginTop:14 }}>
          <button onClick={() => runAction(improveBullet, fallbackImprove)} disabled={loading} style={buttonStyle}>
            {loading ? 'Working...' : 'Improve bullet'}
          </button>
          <button onClick={() => runAction(generateSummary, fallbackSummary)} disabled={loading} style={buttonStyle}>
            {loading ? 'Working...' : 'Generate summary'}
          </button>
          <button onClick={() => runAction(extractKeywords, fallbackKeywords)} disabled={loading} style={buttonStyle}>
            {loading ? 'Working...' : 'Extract ATS keywords'}
          </button>
        </div>

        <div style={{ marginTop:16, padding:'12px 14px', background:'rgba(79,110,247,0.10)', border:'1px solid rgba(79,110,247,0.25)', borderRadius:12, color:'#DDE7FF' }}>
          {status}
        </div>

        <div style={{ marginTop:16, padding:'16px', background:'#0A0A0F', border:'1px solid #1E1E2E', borderRadius:14, minHeight:120, whiteSpace:'pre-wrap', lineHeight:1.7 }}>
          {output || 'Your result will appear here. Try the example or paste your own text.'}
        </div>
      </div>
    </div>
  );
}

const buttonStyle = {
  background:'linear-gradient(135deg, #F5A623, #C4841C)',
  color:'#0A0A0F',
  border:'none',
  borderRadius:999,
  padding:'10px 16px',
  fontWeight:700,
  cursor:'pointer',
  boxShadow:'0 8px 24px rgba(245,166,35,0.16)',
};
