import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ArrowUpRight, Bell, BriefcaseBusiness, Check, ChevronRight, CircleHelp,
  FileText, GraduationCap, LayoutDashboard, Lightbulb, LoaderCircle, LogOut,
  Menu, Search, ShieldCheck, Sparkles, Target, Trash2, UploadCloud, UserRound, X
} from 'lucide-react';

const API = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';
const emptyForm = {
  fullName: '', email: '', phone: '', graduationYear: new Date().getFullYear() + 1,
  skills: '', careerInterests: '', cgpa: '', projectCount: 0,
  experienceMonths: 0, certificationCount: 0
};

async function request(path, options = {}) {
  const response = await fetch(`${API}${path}`, options);
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }
  if (!response.ok) throw new Error(data?.error || data?.message || 'Something went wrong. Please try again.');
  return data;
}

function scoreLabel(score) {
  if (score >= 80) return 'Strong profile coverage';
  if (score >= 60) return 'Good foundation';
  if (score >= 40) return 'Developing profile';
  return 'Room to build';
}

export default function App() {
  const [candidateId, setCandidateId] = useState(() => localStorage.getItem('careerflow_candidate_id'));
  const [candidate, setCandidate] = useState(null);
  const [careerProfile, setCareerProfile] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [score, setScore] = useState(null);
  const [resumeAnalysis, setResumeAnalysis] = useState(null);
  const [recommendations, setRecommendations] = useState([]);
  const [activeTab, setActiveTab] = useState('overview');
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [aiAnalysing, setAiAnalysing] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [mobileMenu, setMobileMenu] = useState(false);

  const loadDashboard = useCallback(async (id) => {
    if (!id) return;
    setLoading(true);
    setError('');
    try {
      const [student, profile, readiness, matches] = await Promise.all([
        request(`/api/v1/candidates/${id}`),
        request(`/api/v1/career/profiles/${id}`),
        request(`/api/v1/career/profiles/${id}/score`),
        request(`/api/v1/career/recommendations/${id}`)
      ]);
      setCandidate(student);
      setCareerProfile(profile);
      if (profile.resumeFileName) {
        try {
          setResumeAnalysis(await request(`/api/v1/career/profiles/${id}/analysis`));
        } catch {
          setResumeAnalysis(null);
        }
      } else {
        setResumeAnalysis(null);
      }
      setForm(current => ({
        ...current, fullName: student.fullName, email: student.email,
        phone: student.phone || '', graduationYear: student.graduationYear || current.graduationYear,
        skills: profile.skills || '', careerInterests: profile.careerInterests || '',
        cgpa: profile.cgpa, projectCount: profile.projectCount,
        experienceMonths: profile.experienceMonths, certificationCount: profile.certificationCount
      }));
      setScore(readiness);
      setRecommendations(matches || []);
    } catch (err) {
      setError(err.message);
      if (err.message.toLowerCase().includes('not found')) {
        localStorage.removeItem('careerflow_candidate_id');
        setCandidateId(null);
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (candidateId) loadDashboard(candidateId);
  }, [candidateId, loadDashboard]);

  const updateField = (event) => {
    const { name, value } = event.target;
    setForm(current => ({ ...current, [name]: value }));
  };

  const saveStudent = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    setMessage('');
    try {
      let id = candidateId;
      if (!id) {
        const student = await request('/api/v1/candidates', {
          method: 'POST', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            fullName: form.fullName, email: form.email, phone: form.phone,
            graduationYear: Number(form.graduationYear)
          })
        });
        id = String(student.id);
        setCandidate(student);
      } else {
        const updatedStudent = await request(`/api/v1/candidates/${id}`, {
          method: 'PUT', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            fullName: form.fullName, email: form.email, phone: form.phone,
            graduationYear: Number(form.graduationYear)
          })
        });
        setCandidate(updatedStudent);
      }
      await request(`/api/v1/career/profiles/${id}`, {
        method: 'PUT', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          skills: form.skills, careerInterests: form.careerInterests,
          cgpa: Number(form.cgpa), projectCount: Number(form.projectCount),
          experienceMonths: Number(form.experienceMonths),
          certificationCount: Number(form.certificationCount)
        })
      });
      localStorage.setItem('careerflow_candidate_id', id);
      setCandidateId(id);
      setMessage('Your profile has been saved.');
      await loadDashboard(id);
      setActiveTab('overview');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const uploadResume = async (file) => {
    if (!file || !candidateId) return;
    setUploading(true);
    setError('');
    setMessage('');
    try {
      const body = new FormData();
      body.append('file', file);
      const result = await request(`/api/v1/career/profiles/${candidateId}/resume`, {
        method: 'POST', body
      });
      setMessage(`Resume analysed: ${result.extractedWordCount} words extracted.`);
      await loadDashboard(candidateId);
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  };

  const runAiAnalysis = async () => {
    if (!candidateId) return;
    setAiAnalysing(true);
    setError('');
    setMessage('');
    try {
      const result = await request(`/api/v1/career/profiles/${candidateId}/analysis/ai`);
      setResumeAnalysis(result);
      setMessage(result.analysisMethod?.includes('Gemini')
        ? 'Gemini AI resume analysis completed.'
        : 'Gemini is not active, so CareerFlow returned its deterministic analysis.');
    } catch (err) {
      setError(err.message);
    } finally {
      setAiAnalysing(false);
    }
  };

  const deleteResume = async () => {
    if (!candidateId) return;
    setUploading(true);
    setError('');
    setMessage('');
    try {
      await request(`/api/v1/career/profiles/${candidateId}/resume`, { method: 'DELETE' });
      setMessage('Your extracted resume data has been deleted. Your student profile is unchanged.');
      await loadDashboard(candidateId);
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  };

  const logout = () => {
    localStorage.removeItem('careerflow_candidate_id');
    setCandidateId(null);
    setCandidate(null);
    setCareerProfile(null);
    setScore(null);
    setResumeAnalysis(null);
    setRecommendations([]);
    setForm(emptyForm);
    setActiveTab('overview');
    setMessage('Demo profile disconnected from this browser. The backend record remains in the demo database.');
  };

  const breakdown = useMemo(() => score?.breakdown ? [
    ['Skills', score.breakdown.skills, 25, 'Your technical and soft skills'],
    ['Academics', score.breakdown.academics, 20, 'Your academic performance'],
    ['Projects', score.breakdown.projects, 20, 'Practical work you can demonstrate'],
    ['Experience', score.breakdown.experience, 15, 'Internships and work exposure'],
    ['Resume quality', score.breakdown.resume, 10, 'Completeness and readable sections'],
    ['Certifications', score.breakdown.certifications, 10, 'Relevant credentials']
  ] : [], [score]);

  const navItems = [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    { id: 'profile', label: 'My profile', icon: UserRound },
    { id: 'resume', label: 'Resume analysis', icon: FileText },
    { id: 'opportunities', label: 'Job matches', icon: BriefcaseBusiness }
  ];

  if (!candidateId) {
    return (
      <main className="welcome-shell">
        <div className="welcome-brand"><span className="brand-mark"><Sparkles size={19} /></span> careerflow</div>
        <section className="welcome-grid">
          <div className="welcome-copy">
            <div className="eyebrow"><span className="eyebrow-dot" /> YOUR CAREER, WITH CLARITY</div>
            <h1>Your next move<br /><span>starts with you.</span></h1>
            <p>Build your student profile, add your resume and discover opportunities that fit the skills you already have — and the ones you're ready to grow.</p>
            <div className="welcome-points">
              <div><span className="point-icon"><Target size={17} /></span><span><b>Know your strengths</b><small>A transparent readiness score, not a mystery number.</small></span></div>
              <div><span className="point-icon"><FileText size={17} /></span><span><b>Make your resume count</b><small>Extract your experience and make your profile clearer.</small></span></div>
              <div><span className="point-icon"><BriefcaseBusiness size={17} /></span><span><b>Find roles worth exploring</b><small>See matches, skill gaps and practical next steps.</small></span></div>
            </div>
          </div>
          <form className="onboarding-card" onSubmit={saveStudent}>
            <div className="card-step">01 <span> / PROFILE SETUP</span></div>
            <h2>Let's get to know you.</h2>
            <p className="form-intro">Start with your details. You can refine everything later.</p>
            <div className="form-grid">
              <label className="field full"><span>Full name</span><input required name="fullName" value={form.fullName} onChange={updateField} placeholder="e.g. Alex Morgan" /></label>
              <label className="field full"><span>Email address</span><input required type="email" name="email" value={form.email} onChange={updateField} placeholder="you@example.com" /></label>
              <label className="field"><span>Phone</span><input name="phone" value={form.phone} onChange={updateField} placeholder="Optional" /></label>
              <label className="field"><span>Graduation year</span><input required type="number" min="2000" max="2100" name="graduationYear" value={form.graduationYear} onChange={updateField} /></label>
            </div>
            <div className="welcome-divider" />
            <h3>Your starting point</h3>
            <div className="form-grid">
              <label className="field"><span>CGPA (out of 10)</span><input required type="number" min="0" max="10" step="0.01" name="cgpa" value={form.cgpa} onChange={updateField} placeholder="e.g. 8.2" /></label>
              <label className="field"><span>Projects completed</span><input required type="number" min="0" max="100" name="projectCount" value={form.projectCount} onChange={updateField} /></label>
              <label className="field full"><span>Skills <small>Separate with commas</small></span><input name="skills" value={form.skills} onChange={updateField} placeholder="Java, Python, SQL, communication..." /></label>
              <label className="field full"><span>Career interests</span><input name="careerInterests" value={form.careerInterests} onChange={updateField} placeholder="Backend development, data science..." /></label>
            </div>
            {error && <div className="alert error">{error}</div>}
            <button className="primary-btn full-btn" disabled={loading}>{loading ? <LoaderCircle className="spin" size={17} /> : 'Create my CareerFlow profile'} <ArrowUpRight size={17} /></button>
            <p className="privacy-note"><ShieldCheck size={14} /> Portfolio demo profile stored in this browser's session and local database.</p>
          </form>
        </section>
        <footer className="welcome-footer"><span>© 2026 CareerFlow</span><span>Built to make career decisions clearer.</span></footer>
      </main>
    );
  }

  return (
    <div className="app-shell">
      <aside className={`sidebar ${mobileMenu ? 'sidebar-open' : ''}`}>
        <div className="sidebar-brand"><span className="brand-mark"><Sparkles size={18} /></span> careerflow</div>
        <div className="workspace-label">WORKSPACE</div>
        <nav className="side-nav">
          {navItems.map(item => {
            const Icon = item.icon;
            return <button key={item.id} className={activeTab === item.id ? 'nav-item active' : 'nav-item'} onClick={() => { setActiveTab(item.id); setMobileMenu(false); }}><Icon size={18} />{item.label}{item.id === 'opportunities' && <span className="nav-count">{recommendations.length}</span>}</button>;
          })}
        </nav>
        <div className="sidebar-bottom">
          <div className="help-card"><div className="help-icon"><Lightbulb size={17} /></div><b>Small steps add up.</b><p>Keep your profile fresh as you learn and build.</p></div>
          <button className="nav-item logout-btn" onClick={logout}><LogOut size={17} /> Forget this browser</button>
          <div className="sidebar-user"><div className="avatar">{(candidate?.fullName || 'S').slice(0, 1).toUpperCase()}</div><div><b>{candidate?.fullName || 'Student'}</b><small>Student workspace</small></div><ChevronRight size={16} /></div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button className="mobile-menu" onClick={() => setMobileMenu(!mobileMenu)}><Menu size={20} /></button>
          <div className="breadcrumb">Workspace <ChevronRight size={14} /> <b>{navItems.find(n => n.id === activeTab)?.label}</b></div>
          <div className="topbar-right"><span className="demo-pill"><span /> DEMO WORKSPACE</span><button className="icon-btn" title="Help"><CircleHelp size={18} /></button><div className="avatar small">{(candidate?.fullName || 'S').slice(0, 1).toUpperCase()}</div></div>
        </header>

        <div className="page-content">
          {error && <div className="alert error"><X size={16} />{error}<button onClick={() => setError('')}><X size={15} /></button></div>}
          {message && <div className="alert success"><Check size={16} />{message}<button onClick={() => setMessage('')}><X size={15} /></button></div>}
          {loading && <div className="loading-strip"><LoaderCircle size={15} className="spin" /> Updating your career profile…</div>}

          {activeTab === 'overview' && (
            <>
              <div className="page-heading"><div><div className="eyebrow">YOUR CAREER SNAPSHOT</div><h1>Good to see you, {candidate?.fullName?.split(' ')[0] || 'there'}.</h1><p>Here's where you stand today. Your next opportunity starts with a clear picture.</p></div><button className="outline-btn" onClick={() => setActiveTab('profile')}><UserRound size={16} /> Edit profile</button></div>
              <section className="overview-grid">
                <div className="readiness-card">
                  <div className="card-topline"><span>PROFILE READINESS</span><span className="live-dot">● LIVE</span></div>
                  <div className="readiness-main">
                    <div className="score-ring" style={{ '--score': `${score?.totalScore || 0}%` }}><div><strong>{Math.round(score?.totalScore || 0)}</strong><small>/ 100</small></div></div>
                    <div className="readiness-copy"><span className="status-chip">{scoreLabel(score?.totalScore || 0)}</span><h2>{score?.interpretation || 'Complete your profile'}</h2><p>Your score reflects the evidence in your profile. It is a guide to help you improve, not a hiring prediction.</p></div>
                  </div>
                  <div className="score-foot"><span><ShieldCheck size={15} /> Transparent scoring rubric</span><button onClick={() => setActiveTab('profile')}>Improve score <ArrowUpRight size={14} /></button></div>
                </div>
                <div className="resume-card">
                  <div className="resume-card-icon"><FileText size={20} /></div>
                  <div className="resume-card-content"><span>RESUME STATUS</span><h3>{score?.breakdown?.resume > 0 ? 'Resume analysed' : 'Add your resume'}</h3><p>{score?.breakdown?.resume > 0 ? 'Your resume text has been extracted.' : 'Upload a PDF or Word file to unlock a fuller profile analysis.'}</p></div>
                  <button className="upload-mini" onClick={() => setActiveTab('resume')}>{score?.breakdown?.resume > 0 ? 'View' : 'Upload'} <ArrowUpRight size={14} /></button>
                </div>
              </section>
              <section className="content-grid">
                <div className="panel">
                  <div className="panel-heading"><div><h3>Readiness breakdown</h3><p>How each part contributes to your score</p></div><span className="subtle-tag">OUT OF 100</span></div>
                  <div className="breakdown-list">
                    {breakdown.map(([label, value, max, hint]) => <div className="breakdown-row" key={label}><div className="breakdown-label"><span>{label}</span><small>{hint}</small></div><div className="bar-track"><div className="bar-fill" style={{ width: `${Math.min(100, value / max * 100)}%` }} /></div><b>{value}<small> / {max}</small></b></div>)}
                  </div>
                </div>
                <div className="panel next-steps">
                  <div className="panel-heading"><div><h3>Recommended next steps</h3><p>Focus on what moves you forward</p></div><span className="sparkle-soft"><Sparkles size={17} /></span></div>
                  {(score?.recommendations || ['Complete your profile to see personalised next steps.']).slice(0, 4).map((item, index) => <div className="next-step" key={item}><span className="step-number">0{index + 1}</span><p>{item}</p></div>)}
                  <button className="text-link" onClick={() => setActiveTab('profile')}>Review my profile <ArrowUpRight size={14} /></button>
                </div>
              </section>
              <section className="panel matches-preview">
                <div className="panel-heading"><div><h3>Opportunities worth exploring</h3><p>Roles ranked by overlap with your current skills</p></div><button className="text-link" onClick={() => setActiveTab('opportunities')}>View all matches <ArrowUpRight size={14} /></button></div>
                <div className="job-preview-grid">{recommendations.slice(0, 3).map(job => <JobCard key={job.jobId} job={job} compact />)}</div>
                {!recommendations.length && <div className="empty-state">No sample opportunities are available yet.</div>}
              </section>
            </>
          )}

          {activeTab === 'profile' && (
            <section className="form-page">
              <div className="page-heading"><div><div className="eyebrow">YOUR FOUNDATION</div><h1>Student profile</h1><p>Keep your academic and career details accurate. They're the foundation of your recommendations.</p></div></div>
              <form className="panel profile-form" onSubmit={saveStudent}>
                <div className="form-section-title"><span className="section-icon"><UserRound size={17} /></span><div><h3>Personal details</h3><p>Basic information for your student profile</p></div></div>
                <div className="form-grid">
                  <label className="field"><span>Full name</span><input required name="fullName" value={form.fullName} onChange={updateField} /></label>
                  <label className="field"><span>Email address</span><input required type="email" name="email" value={form.email} onChange={updateField} /></label>
                  <label className="field"><span>Phone</span><input name="phone" value={form.phone} onChange={updateField} /></label>
                  <label className="field"><span>Graduation year</span><input required type="number" name="graduationYear" value={form.graduationYear} onChange={updateField} /></label>
                </div>
                <div className="form-section-title separated"><span className="section-icon"><GraduationCap size={18} /></span><div><h3>Academic & career information</h3><p>Help us understand your current experience</p></div></div>
                <div className="form-grid">
                  <label className="field"><span>CGPA (out of 10)</span><input required type="number" min="0" max="10" step="0.01" name="cgpa" value={form.cgpa} onChange={updateField} /></label>
                  <label className="field"><span>Projects completed</span><input required type="number" min="0" max="100" name="projectCount" value={form.projectCount} onChange={updateField} /></label>
                  <label className="field"><span>Experience (months)</span><input required type="number" min="0" max="600" name="experienceMonths" value={form.experienceMonths} onChange={updateField} /></label>
                  <label className="field"><span>Certifications</span><input required type="number" min="0" max="100" name="certificationCount" value={form.certificationCount} onChange={updateField} /></label>
                  <label className="field full"><span>Skills <small>Comma-separated</small></span><textarea name="skills" value={form.skills} onChange={updateField} rows="3" placeholder="Java, Python, SQL, React, communication..." /></label>
                  <label className="field full"><span>Career interests</span><textarea name="careerInterests" value={form.careerInterests} onChange={updateField} rows="2" placeholder="What kind of work would you like to explore?" /></label>
                </div>
                <div className="form-actions"><span><ShieldCheck size={15} /> Your score updates when you save.</span><button className="primary-btn" disabled={loading}>{loading ? <LoaderCircle size={16} className="spin" /> : 'Save changes'} <Check size={16} /></button></div>
              </form>
            </section>
          )}

          {activeTab === 'resume' && (
            <section className="form-page">
              <div className="page-heading"><div><div className="eyebrow">RESUME INTELLIGENCE</div><h1>Resume analysis</h1><p>Upload your latest resume. CareerFlow extracts readable text to help build your profile and match relevant roles.</p></div></div>
              <div className="resume-layout">
                <div className="panel upload-panel">
                  <div className="upload-illustration"><FileText size={28} /></div>
                  <h2>{score?.breakdown?.resume > 0 ? 'Update your resume' : 'Upload your resume'}</h2>
                  <p>Choose a clear, text-based document. Scanned image-only PDFs are not supported yet.</p>
                  <label className="drop-zone">
                    <input type="file" accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document" onChange={event => uploadResume(event.target.files?.[0])} disabled={uploading} />
                    {uploading ? <LoaderCircle size={25} className="spin" /> : <UploadCloud size={26} />}
                    <b>{uploading ? 'Analysing your resume…' : 'Click to choose a file'}</b>
                    <span>PDF, DOCX or DOC · Maximum 5 MB</span>
                  </label>
                  <div className="upload-security"><ShieldCheck size={16} /><span>Extracted text is stored by this demo backend. If Gemini is enabled, resume text is sent to Google for AI analysis. Use synthetic demo data only.</span></div>
                </div>
                <div className="panel extraction-panel">
                  <div className="panel-heading"><div><h3>What we look for</h3><p>Readable sections that help us understand your experience</p></div><Sparkles size={18} className="accent-icon" /></div>
                  {['Education & academic background', 'Technical and soft skills', 'Projects & practical work', 'Internships & experience', 'Certifications'].map((item, i) => <div className="extract-item" key={item}><span className="extract-check"><Check size={13} /></span>{item}</div>)}
                  <div className="extraction-note"><b>You're in control.</b><p>Resume extraction can make mistakes. Review your profile and correct anything that isn't accurate before relying on the score.</p></div>
                </div>
              </div>
              {careerProfile?.resumeFileName && <div className="panel uploaded-file"><span className="file-icon"><FileText size={20} /></span><div><b>{careerProfile.resumeFileName}</b><small>Resume uploaded and text extracted</small></div><span className="uploaded-status"><Check size={14} /> Analysed</span><button className="secondary-btn" type="button" onClick={runAiAnalysis} disabled={uploading || aiAnalysing}>{aiAnalysing ? <LoaderCircle size={14} className="spin" /> : <Sparkles size={14} />} {aiAnalysing ? 'Analysing with AI…' : 'Run AI analysis'}</button><button className="secondary-btn" type="button" onClick={deleteResume} disabled={uploading || aiAnalysing}><Trash2 size={14} /> Delete resume data</button></div>}
              {resumeAnalysis && <div className="panel analysis-results">
                <div className="panel-heading"><div><h3>What we found in your resume</h3><p>{resumeAnalysis.extractedWordCount} words · {resumeAnalysis.analysisMethod}</p></div><span className="status-chip">{resumeAnalysis.analysisMethod?.includes('Gemini') ? 'GEMINI AI ANALYSIS' : 'RULE-BASED ANALYSIS'}</span></div>
                <div className="analysis-columns">
                  <div><b className="analysis-label">Detected skills</b><div className="analysis-pills">{resumeAnalysis.detectedSkills.map(skill => <span className="skill-pill matched" key={skill}>{skill}</span>)}{!resumeAnalysis.detectedSkills.length && <small>No catalogue skills detected yet.</small>}</div></div>
                  <div><b className="analysis-label">Sections found</b><div className="analysis-pills">{resumeAnalysis.detectedSections.map(section => <span className="skill-pill matched" key={section}>{section}</span>)}</div></div>
                </div>
                <div className="analysis-suggestions"><b>Suggestions to improve</b>{resumeAnalysis.improvementSuggestions.map((item, index) => <p key={index}>• {item}</p>)}</div>
                <p className="analysis-disclaimer">{resumeAnalysis.note}</p>
              </div>}
            </section>
          )}

          {activeTab === 'opportunities' && (
            <section className="form-page">
              <div className="page-heading"><div><div className="eyebrow">YOUR NEXT OPPORTUNITY</div><h1>Job matches</h1><p>Explore sample roles ranked by how closely their detected skills overlap with your profile.</p></div><div className="match-total"><b>{recommendations.length}</b><span>active roles</span></div></div>
              <div className="match-explainer"><Sparkles size={17} /><span><b>How matching works</b> — match scores show skill overlap with each job description. They are guidance, not a guarantee of selection.</span></div>
              <div className="jobs-list">{recommendations.map(job => <JobCard key={job.jobId} job={job} />)}</div>
              {!recommendations.length && <div className="panel empty-state">No active sample roles found. Add jobs to the backend catalogue to see recommendations.</div>}
            </section>
          )}
          <footer className="page-footer"><span>CareerFlow © 2026</span><span>Profile readiness is guidance, not a hiring decision.</span></footer>
        </div>
      </main>
    </div>
  );
}

function JobCard({ job, compact = false }) {
  return (
    <article className={compact ? 'job-card compact' : 'job-card'}>
      <div className="job-card-top"><div className="company-avatar">{job.company?.slice(0, 1) || 'C'}</div><div className="job-title-wrap"><h4>{job.jobTitle}</h4><p>{job.company} <span>·</span> {job.location}</p></div><div className="match-score"><b>{Math.round(job.matchScore)}%</b><small>match</small></div></div>
      <div className="job-skill-row">{(job.matchedSkills || []).slice(0, compact ? 3 : 5).map(skill => <span className="skill-pill matched" key={skill}><Check size={11} />{skill}</span>)}{(job.skillsToExplore || []).slice(0, compact ? 1 : 3).map(skill => <span className="skill-pill missing" key={skill}>{skill}</span>)}</div>
      {!compact && <p className="job-explanation">{job.explanation}</p>}
      <div className="job-card-bottom"><span><Target size={14} /> {job.matchedSkills?.length || 0} skills matched</span><span className="job-explore">Explore role <ArrowUpRight size={14} /></span></div>
    </article>
  );
}
