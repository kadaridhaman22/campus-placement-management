import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import type { FormEvent } from "react";
import {
  GoogleAuthProvider,
  RecaptchaVerifier,
  onAuthStateChanged,
  signInWithPhoneNumber,
  signInWithPopup,
  signOut,
  linkWithPopup,
  linkWithPhoneNumber,
  type ConfirmationResult,
  type User,
} from "firebase/auth";
import { api, ApiError } from "./api";
import { auth, firebaseConfigured, googleProvider } from "./firebase";

type PortalRole = "STUDENT" | "RECRUITER" | "PLACEMENT_OFFICER";
type AccountStatus = { registered: boolean; displayName: string | null; email: string | null; role: PortalRole | null; companyName: string | null };
type Job = { id: number; title: string; company: string; location: string; description: string; salaryRange?: string; active: boolean; createdAt: string };
type Application = { id: number; candidateId: number; candidateName: string; jobId: number; jobTitle: string; company: string; status: string; appliedAt: string };

type ApplicationStatusHistory = { id: number; applicationId: number; fromStatus: string | null; toStatus: string; note: string; changedAt: string };

type Candidate = { id: number; fullName: string; email: string; phone?: string; graduationYear?: number };
type RegistryEntry = { id: number; studentNumber: string; fullName: string; universityEmail: string; graduationYear: number; active: boolean; claimed: boolean };
type PortalUser = { id: number; displayName: string; email: string; role: string; companyName?: string; active: boolean };

const initialStatus: AccountStatus = { registered: false, displayName: null, email: null, role: null, companyName: null };
const messageOf = (error: unknown) => error instanceof ApiError ? error.message : error instanceof Error ? error.message : "Something went wrong. Please try again.";

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [account, setAccount] = useState<AccountStatus>(initialStatus);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [phone, setPhone] = useState("+91");
  const [otp, setOtp] = useState("");
  const [confirmation, setConfirmation] = useState<ConfirmationResult | null>(null);
  const [linkPhone, setLinkPhone] = useState("");
  const [linkOtp, setLinkOtp] = useState("");
  const [linkConfirmation, setLinkConfirmation] = useState<ConfirmationResult | null>(null);
  const recaptcha = useRef<RecaptchaVerifier | null>(null);
  const linkRecaptcha = useRef<RecaptchaVerifier | null>(null);
  const [studentNumber, setStudentNumber] = useState("");
  const [activeTab, setActiveTab] = useState("overview");
  const [jobs, setJobs] = useState<Job[]>([]);
  const [applications, setApplications] = useState<Application[]>([]);
  const [profile, setProfile] = useState<Candidate | null>(null);
  const [registry, setRegistry] = useState<RegistryEntry[]>([]);
  const [portalUsers, setPortalUsers] = useState<PortalUser[]>([]);
  const [jobForm, setJobForm] = useState({ title: "", location: "Hyderabad", description: "", salaryRange: "" });
  const [registryForm, setRegistryForm] = useState({ studentNumber: "", fullName: "", universityEmail: "", graduationYear: "2026" });
  const [recruiterForm, setRecruiterForm] = useState({ firebaseUid: "", email: "", displayName: "", companyName: "" });
  const [applicantRows, setApplicantRows] = useState<Application[]>([]);
  const [selectedJob, setSelectedJob] = useState<number | null>(null);

  const refreshAccount = useCallback(async (signedInUser: User) => {
    try {
      const status = await api<AccountStatus>("/api/v1/auth/me", {}, signedInUser);
      setAccount(status);
      if (!status.registered) setActiveTab("overview");
    } catch (e) {
      setError(messageOf(e));
    }
  }, []);

  useEffect(() => {
    if (!auth) { setAuthReady(true); return; }
    return onAuthStateChanged(auth, async (current) => {
      setUser(current);
      setAuthReady(true);
      setError("");
      setNotice("");
      setAccount(initialStatus);
      setJobs([]);
      setApplications([]);
      setProfile(null);
      if (current) await refreshAccount(current);
    });
  }, [refreshAccount]);

  const loadData = useCallback(async () => {
    if (!user || !account.registered || !account.role) return;
    setBusy(true);
    setError("");
    try {
      const publicJobs = await api<Job[]>("/api/v1/jobs?activeOnly=true", {}, user);
      setJobs(publicJobs);
      if (account.role === "STUDENT") {
        const [myApplications, myProfile] = await Promise.all([
          api<Application[]>("/api/v1/applications/me", {}, user),
          api<Candidate>("/api/v1/candidates/me", {}, user),
        ]);
        setApplications(myApplications);
        setProfile(myProfile);
      } else if (account.role === "RECRUITER") {
        const owned = await api<Job[]>("/api/v1/jobs/mine", {}, user);
        setJobs(owned);
      } else {
        const [students, accounts] = await Promise.all([
          api<RegistryEntry[]>("/api/v1/admin/student-registry", {}, user),
          api<PortalUser[]>("/api/v1/admin/users", {}, user),
        ]);
        setRegistry(students);
        setPortalUsers(accounts);
        const allJobs = await api<Job[]>("/api/v1/jobs?activeOnly=false", {}, user);
        setJobs(allJobs);
      }
    } catch (e) {
      setError(messageOf(e));
    } finally {
      setBusy(false);
    }
  }, [user, account.registered, account.role]);

  useEffect(() => { void loadData(); }, [loadData]);

  const signInGoogle = async () => {
    if (!auth) return;
    setBusy(true); setError("");
    try { await signInWithPopup(auth, googleProvider); }
    catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const sendPhoneCode = async () => {
    if (!auth) return;
    setBusy(true); setError("");
    try {
      if (!recaptcha.current) recaptcha.current = new RecaptchaVerifier(auth, "recaptcha-container", { size: "invisible" });
      setConfirmation(await signInWithPhoneNumber(auth, phone.trim(), recaptcha.current));
      setNotice("Verification code sent. Check your SMS messages.");
    } catch (e) {
      setError(messageOf(e));
      recaptcha.current?.clear(); recaptcha.current = null;
    } finally { setBusy(false); }
  };

  const verifyPhoneCode = async () => {
    if (!confirmation) return;
    setBusy(true); setError("");
    try { await confirmation.confirm(otp.trim()); setConfirmation(null); setOtp(""); }
    catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const connectGoogle = async () => {
    if (!user) return;
    setBusy(true); setError("");
    try {
      await linkWithPopup(user, new GoogleAuthProvider());
      await user.reload();
      setUser(auth?.currentUser ?? user);
      await refreshAccount(auth?.currentUser ?? user);
      setNotice("Google sign-in is now linked to this account. Both sign-in methods keep the same Firebase user ID.");
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const sendLinkPhoneCode = async () => {
    if (!user || !auth) return;
    setBusy(true); setError("");
    try {
      if (!linkRecaptcha.current) linkRecaptcha.current = new RecaptchaVerifier(auth, "link-recaptcha-container", { size: "invisible" });
      setLinkConfirmation(await linkWithPhoneNumber(user, linkPhone.trim(), linkRecaptcha.current));
      setNotice("A code was sent to link this phone number to your existing account.");
    } catch (e) {
      setError(messageOf(e));
      linkRecaptcha.current?.clear(); linkRecaptcha.current = null;
    } finally { setBusy(false); }
  };

  const verifyLinkPhoneCode = async () => {
    if (!linkConfirmation || !user) return;
    setBusy(true); setError("");
    try {
      await linkConfirmation.confirm(linkOtp.trim());
      await user.reload();
      setUser(auth?.currentUser ?? user);
      setLinkConfirmation(null); setLinkOtp("");
      setNotice("Phone number linked successfully. It will sign in to this same account.");
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const registerStudent = async (event: FormEvent) => {
    event.preventDefault();
    if (!user) return;
    setBusy(true); setError("");
    try {
      const response = await api<PortalUser>("/api/v1/auth/register/student", {
        method: "POST", body: JSON.stringify({ studentNumber: studentNumber.trim() }),
      }, user);
      await refreshAccount(user);
      setNotice(`Welcome, ${response.displayName}. Your SR University student profile has been activated.`);
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const submitJob = async (event: FormEvent) => {
    event.preventDefault();
    setBusy(true); setError("");
    try {
      await api<Job>("/api/v1/jobs", { method: "POST", body: JSON.stringify({ ...jobForm, company: account.companyName || "SR University Placement Office" }) }, user);
      setJobForm({ title: "", location: "Hyderabad", description: "", salaryRange: "" });
      setNotice("Vacancy created successfully.");
      await loadData();
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const applyForJob = async (jobId: number) => {
    setBusy(true); setError("");
    try {
      await api<Application>("/api/v1/applications/me", { method: "POST", body: JSON.stringify({ jobId }) }, user);
      setNotice("Application submitted. Track its progress in My Applications.");
      await loadData();
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const withdrawApplication = async (applicationId: number) => {
    if (!user) return;
    setBusy(true); setError("");
    try {
      await api<Application>(`/api/v1/applications/${applicationId}/withdraw`, { method: "POST" }, user);
      setNotice("Application withdrawn successfully.");
      await loadData();
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const changeApplicationStatus = async (applicationId: number, status: string) => {
    setBusy(true); setError("");
    try {
      await api<Application>(`/api/v1/applications/${applicationId}/status`, { method: "PATCH", body: JSON.stringify({ status }) }, user);
      if (selectedJob) await openApplicants(selectedJob);
      setNotice(`Application moved to ${status.replaceAll("_", " ").toLowerCase()}.`);
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const openApplicants = async (jobId: number) => {
    setSelectedJob(jobId); setActiveTab("applicants"); setBusy(true); setError("");
    try { setApplicantRows(await api<Application[]>(`/api/v1/applications/job/${jobId}`, {}, user)); }
    catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const addStudent = async (event: FormEvent) => {
    event.preventDefault(); setBusy(true); setError("");
    try {
      await api<RegistryEntry>("/api/v1/admin/student-registry", {
        method: "POST", body: JSON.stringify({ ...registryForm, graduationYear: Number(registryForm.graduationYear) }),
      }, user);
      setRegistryForm({ studentNumber: "", fullName: "", universityEmail: "", graduationYear: "2026" });
      setNotice("Student added to the approved registry."); await loadData();
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const addRecruiter = async (event: FormEvent) => {
    event.preventDefault(); setBusy(true); setError("");
    try {
      await api<PortalUser>("/api/v1/admin/recruiters", { method: "POST", body: JSON.stringify(recruiterForm) }, user);
      setRecruiterForm({ firebaseUid: "", email: "", displayName: "", companyName: "" });
      setNotice("Recruiter account provisioned. They can sign in using the matching Firebase account."); await loadData();
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const closeJob = async (jobId: number) => {
    setBusy(true); setError("");
    try {
      await api<Job>(`/api/v1/jobs/${jobId}/close`, { method: "PATCH" }, user);
      setNotice("Vacancy closed."); await loadData();
    } catch (e) { setError(messageOf(e)); }
    finally { setBusy(false); }
  };

  const currentProviders = useMemo(() => new Set(user?.providerData.map((p) => p.providerId) || []), [user]);
  const roleLabel = account.role === "PLACEMENT_OFFICER" ? "Placement office" : account.role === "RECRUITER" ? "Recruiter workspace" : "Student workspace";

  if (!authReady) return <div className="boot-screen"><div className="brand-mark">SR</div><span>Opening your placement workspace…</span></div>;

  if (!user) return <SignIn
    phone={phone} setPhone={setPhone} otp={otp} setOtp={setOtp}
    hasConfirmation={!!confirmation} busy={busy} error={error} notice={notice}
    onGoogle={signInGoogle} onSendCode={sendPhoneCode} onVerifyCode={verifyPhoneCode}
    onCancelCode={() => { setConfirmation(null); setOtp(""); }}
  />;

  if (!account.registered) return <div className="onboarding-shell">
    <div className="onboarding-card">
      <Brand/>
      <span className="eyebrow">SR UNIVERSITY · STUDENT ACCESS</span>
      <h1>Activate your student profile</h1>
      <p className="muted">Enter the student number supplied by the SR University placement office. Your verified university email must match the approved student list.</p>
      {(!user.email || !user.emailVerified) && <div className="notice warning">
        <strong>One more identity step</strong>
        <p>Student registration needs a verified university email. Link your Google account first, or sign in with Google using your university email.</p>
        <button className="button secondary" onClick={connectGoogle} disabled={busy || currentProviders.has("google.com")}>
          {currentProviders.has("google.com") ? "Google account linked" : "Link Google account"}
        </button>
      </div>}
      <form onSubmit={registerStudent} className="stack">
        <label>SRU student number<input value={studentNumber} onChange={(e) => setStudentNumber(e.target.value)} placeholder="Enter your official student number" required maxLength={40}/></label>
        <button className="button primary full" disabled={busy || !user.emailVerified}>{busy ? "Verifying…" : "Verify & activate profile"}</button>
      </form>
      <p className="fine-print">Only records uploaded by an authorised placement officer can be claimed. A student number alone does not create an account.</p>
      <Notice error={error} notice={notice}/>
      <button className="text-button" onClick={() => auth && signOut(auth)}>Sign out</button>
    </div>
  </div>;

  return <div className="app-shell">
    <aside className="sidebar">
      <Brand/>
      <div className="sidebar-divider"/>
      <div className="nav-caption">WORKSPACE</div>
      <nav>
        <NavItem active={activeTab === "overview"} icon="◫" label="Overview" onClick={() => setActiveTab("overview")}/>
        {account.role === "STUDENT" && <>
          <NavItem active={activeTab === "opportunities"} icon="⌕" label="Opportunities" onClick={() => setActiveTab("opportunities")}/>
          <NavItem active={activeTab === "applications"} icon="▤" label="My applications" onClick={() => setActiveTab("applications")}/>
          <NavItem active={activeTab === "profile"} icon="◉" label="My profile" onClick={() => setActiveTab("profile")}/>
        </>}
        {account.role === "RECRUITER" && <>
          <NavItem active={activeTab === "jobs"} icon="▦" label="My vacancies" onClick={() => setActiveTab("jobs")}/>
          <NavItem active={activeTab === "create"} icon="＋" label="Create vacancy" onClick={() => setActiveTab("create")}/>
          <NavItem active={activeTab === "applicants"} icon="♙" label="Applicants" onClick={() => setActiveTab("applicants")}/>
        </>}
        {account.role === "PLACEMENT_OFFICER" && <>
          <NavItem active={activeTab === "students"} icon="♙" label="Student registry" onClick={() => setActiveTab("students")}/>
          <NavItem active={activeTab === "users"} icon="◎" label="Portal users" onClick={() => setActiveTab("users")}/>
          <NavItem active={activeTab === "jobs"} icon="▦" label="All vacancies" onClick={() => setActiveTab("jobs")}/>
        </>}
      </nav>
      <div className="sidebar-footer">
        <div className="security-chip"><span className="green-dot"/> Secure session</div>
        <div className="profile-mini"><div className="avatar">{(account.displayName || user.displayName || "S").slice(0,1).toUpperCase()}</div><div className="profile-mini-text"><strong>{account.displayName || user.displayName || "Portal user"}</strong><span>{roleLabel}</span></div><button className="icon-button" title="Sign out" onClick={() => auth && signOut(auth)}>↗</button></div>
      </div>
    </aside>

    <main className="main-panel">
      <header className="topbar">
        <div><div className="breadcrumb">SR UNIVERSITY <span>/</span> {roleLabel.toUpperCase()}</div><h2>{tabTitle(activeTab, account.role)}</h2></div>
        <div className="topbar-actions"><span className="academic-chip">ACADEMIC YEAR 2026–27</span><div className="avatar top-avatar">{(account.displayName || "S").slice(0,1).toUpperCase()}</div></div>
      </header>
      <div className="content-area">
        <Notice error={error} notice={notice}/>
        {busy && <div className="loading-line"/>}
        {activeTab === "overview" && <Overview role={account.role!} displayName={account.displayName || "there"} jobs={jobs} applications={applications} registry={registry} portalUsers={portalUsers} onExplore={() => setActiveTab(account.role === "STUDENT" ? "opportunities" : "jobs")} onCreate={() => setActiveTab("create")} onApplicants={openApplicants}/>}
        {account.role === "STUDENT" && activeTab === "opportunities" && <StudentOpportunities jobs={jobs} applications={applications} onApply={applyForJob}/>}
        {account.role === "STUDENT" && activeTab === "applications" && <StudentApplications applications={applications} onWithdraw={withdrawApplication}/>}
        {account.role === "STUDENT" && activeTab === "profile" && <StudentProfile profile={profile} user={user} linked={currentProviders} onLinkGoogle={connectGoogle} onLinkPhone={() => setActiveTab("link-phone")}/>}
        {account.role === "STUDENT" && activeTab === "link-phone" && <LinkPhone phone={linkPhone} setPhone={setLinkPhone} otp={linkOtp} setOtp={setLinkOtp} hasConfirmation={!!linkConfirmation} busy={busy} error={error} notice={notice} onSend={sendLinkPhoneCode} onVerify={verifyLinkPhoneCode} onCancel={() => setLinkConfirmation(null)}/>}
        {account.role === "RECRUITER" && activeTab === "jobs" && <RecruiterJobs jobs={jobs} onCreate={() => setActiveTab("create")} onApplicants={openApplicants} onClose={closeJob}/>}
        {account.role === "RECRUITER" && activeTab === "create" && <CreateJob form={jobForm} setForm={setJobForm} onSubmit={submitJob} busy={busy} company={account.companyName || "Approved company"}/>}
        {account.role === "RECRUITER" && activeTab === "applicants" && <Applicants applications={applicantRows} jobs={jobs} selectedJob={selectedJob} onSelect={openApplicants} onStatus={changeApplicationStatus}/>}
        {account.role === "PLACEMENT_OFFICER" && activeTab === "students" && <StudentRegistry registry={registry} form={registryForm} setForm={setRegistryForm} onSubmit={addStudent} busy={busy}/>}
        {account.role === "PLACEMENT_OFFICER" && activeTab === "users" && <PortalUsers users={portalUsers} form={recruiterForm} setForm={setRecruiterForm} onSubmit={addRecruiter} busy={busy}/>}
        {account.role === "PLACEMENT_OFFICER" && activeTab === "jobs" && <AdminJobs jobs={jobs}/>}
        <footer className="page-footer"><span>SR University Placement Portal</span><span>Built for campus recruitment · 2026</span></footer>
      </div>
    </main>
    <div id="link-recaptcha-container"/>
  </div>;
}

function Brand() {
  return <div className="brand"><div className="brand-mark">SR</div><div><strong>SR UNIVERSITY</strong><span>PLACEMENT PORTAL</span></div></div>;
}

function SignIn(props: {
  phone:string;setPhone:(v:string)=>void;otp:string;setOtp:(v:string)=>void;hasConfirmation:boolean;busy:boolean;error:string;notice:string;
  onGoogle:()=>void;onSendCode:()=>void;onVerifyCode:()=>void;onCancelCode:()=>void;
}) {
  return <div className="signin-shell">
    <div className="signin-visual">
      <div className="visual-top"><Brand/><span className="visual-year">CAREERS · 2026/27</span></div>
      <div className="visual-copy"><span className="eyebrow light">YOUR NEXT CHAPTER STARTS HERE</span><h1>Where ambition<br/>meets opportunity.</h1><p>One campus. A world of possibilities. Discover placements, connect with employers and take the next step in your career.</p></div>
      <div className="visual-bottom"><div className="visual-stat"><strong>01</strong><span>Discover opportunities</span></div><div className="visual-stat"><strong>02</strong><span>Apply with confidence</span></div><div className="visual-stat"><strong>03</strong><span>Track your journey</span></div></div>
    </div>
    <div className="signin-main">
      <div className="signin-inner">
        <div className="mobile-brand"><Brand/></div>
        <span className="eyebrow">SR UNIVERSITY · PLACEMENT CELL</span>
        <h2>Welcome to your<br/>career workspace.</h2>
        <p className="muted">Sign in to continue to the placement portal.</p>
        {!firebaseConfigured && <div className="notice warning"><strong>Firebase setup required</strong><p>Add your Firebase web app values to <code>frontend/.env.local</code>. See <code>frontend/.env.example</code>.</p></div>}
        <button className="button google-button" onClick={props.onGoogle} disabled={!firebaseConfigured || props.busy}><GoogleIcon/>Continue with Google</button>
        <div className="or-divider"><span/>OR CONTINUE WITH MOBILE<span/></div>
        {!props.hasConfirmation ? <div className="phone-form">
          <label>Mobile number <input type="tel" value={props.phone} onChange={(e)=>props.setPhone(e.target.value)} placeholder="+91 98765 43210"/></label>
          <button className="button primary full" onClick={props.onSendCode} disabled={!firebaseConfigured || props.busy || props.phone.trim().length<8}>{props.busy?"Sending code…":"Send one-time code"}</button>
        </div> : <div className="phone-form">
          <label>6-digit verification code <input inputMode="numeric" autoComplete="one-time-code" value={props.otp} onChange={(e)=>props.setOtp(e.target.value)} placeholder="Enter SMS code" maxLength={6}/></label>
          <button className="button primary full" onClick={props.onVerifyCode} disabled={props.busy || props.otp.trim().length<6}>{props.busy?"Verifying…":"Verify & sign in"}</button>
          <button className="text-button" onClick={props.onCancelCode}>Use a different number</button>
        </div>}
        <div id="recaptcha-container"/>
        <Notice error={props.error} notice={props.notice}/>
        <p className="fine-print">By continuing, you agree to use this portal for legitimate university placement activity. Access is subject to SR University verification and role approval.</p>
      </div>
    </div>
  </div>;
}

function GoogleIcon(){return <svg viewBox="0 0 24 24" aria-hidden="true"><path fill="#4285F4" d="M21.6 12.23c0-.72-.06-1.42-.18-2.1H12v3.97h5.38a4.6 4.6 0 0 1-2 3.02v2.52h3.24c1.9-1.75 2.98-4.33 2.98-7.41Z"/><path fill="#34A853" d="M12 22c2.7 0 4.97-.9 6.62-2.44l-3.24-2.52c-.9.6-2.05.96-3.38.96-2.6 0-4.8-1.76-5.59-4.13H3.06v2.6A10 10 0 0 0 12 22Z"/><path fill="#FBBC05" d="M6.41 13.87a6 6 0 0 1 0-3.74v-2.6H3.06a10 10 0 0 0 0 8.94l3.35-2.6Z"/><path fill="#EA4335" d="M12 5.98c1.47 0 2.79.5 3.83 1.52l2.87-2.87A9.6 9.6 0 0 0 12 2a10 10 0 0 0-8.94 5.53l3.35 2.6C7.2 7.74 9.4 5.98 12 5.98Z"/></svg>;}

function Notice({error,notice}:{error:string;notice:string}) {
  if(!error&&!notice)return null;
  return <div className={`notice ${error?"error":"success"}`}>{error||notice}</div>;
}

function NavItem({active,icon,label,onClick}:{active:boolean;icon:string;label:string;onClick:()=>void}) {
  return <button className={`nav-item ${active?"active":""}`} onClick={onClick}><span className="nav-icon">{icon}</span>{label}{active&&<span className="nav-active-dot"/>}</button>;
}

function tabTitle(tab:string,role:PortalRole|null) {
  const titles:Record<string,string>={overview:"Overview",opportunities:"Explore opportunities",applications:"My applications",profile:"My profile","link-phone":"Link mobile number",jobs:role==="RECRUITER"?"My vacancies":"All vacancies",create:"Create vacancy",applicants:"Applicant pipeline",students:"Approved student registry",users:"Portal access"};
  return titles[tab]||"Overview";
}

function Overview({role,displayName,jobs,applications,registry,portalUsers,onExplore,onCreate,onApplicants}:{role:PortalRole;displayName:string;jobs:Job[];applications:Application[];registry:RegistryEntry[];portalUsers:PortalUser[];onExplore:()=>void;onCreate:()=>void;onApplicants:(id:number)=>void}) {
  const student=role==="STUDENT";const recruiter=role==="RECRUITER";
  const hired=applications.filter(a=>a.status==="HIRED").length;
  return <div className="stack-lg">
    <section className="welcome-banner"><div><span className="eyebrow light">{student?"STUDENT DASHBOARD":recruiter?"RECRUITER DASHBOARD":"PLACEMENT OFFICE DASHBOARD"}</span><h1>{greeting()}, {displayName.split(" ")[0]}.</h1><p>{student?"Your next opportunity could be one application away.":"Keep your campus recruitment activity moving with a clear view of what needs attention."}</p><button className="button banner-button" onClick={student?onExplore:recruiter?onCreate:()=>onExplore()}>{student?"Explore opportunities":recruiter?"Post a vacancy":"Manage placements"} <span>→</span></button></div><div className="banner-art"><div className="art-circle circle-one"/><div className="art-circle circle-two"/><div className="art-card"><span>SRU</span><strong>{student?"Your future.":recruiter?"Find talent.":"Campus talent."}</strong><small>Move forward with purpose</small></div></div></section>
    <section className="stats-grid">
      <StatCard label={student?"Open opportunities":recruiter?"Your vacancies":"Total vacancies"} value={jobs.length.toString()} hint={student?"Available to explore":recruiter?"Managed by your company":"Across the portal"} icon="▦"/>
      <StatCard label={student?"Applications sent":recruiter?"Applicants received":"Students registered"} value={student?applications.length.toString():recruiter?"—":registry.length.toString()} hint={student?"Your active placement journey":recruiter?"Open a vacancy to review":"Approved student records"} icon="▤"/>
      <StatCard label={student?"Offers received":recruiter?"Active listings":"Portal accounts"} value={student?hired.toString():recruiter?jobs.filter(j=>j.active).length.toString():portalUsers.length.toString()} hint={student?"Congratulations on your progress":recruiter?"Currently accepting applications":"Students, recruiters and officers"} icon="✧"/>
    </section>
    {student?<section className="panel"><div className="panel-heading"><div><span className="eyebrow">CURATED FOR YOUR JOURNEY</span><h3>Recently added opportunities</h3></div><button className="text-link" onClick={onExplore}>View all <span>→</span></button></div><JobList jobs={jobs.slice(0,3)} applications={applications} onApply={()=>onExplore()}/></section>
    :recruiter?<section className="panel"><div className="panel-heading"><div><span className="eyebrow">RECRUITMENT ACTIVITY</span><h3>Your recent vacancies</h3></div><button className="text-link" onClick={onCreate}>Create new <span>→</span></button></div>{jobs.length?jobs.slice(0,4).map(j=><div className="simple-row" key={j.id}><div className="company-icon">{j.company.slice(0,1)}</div><div className="row-main"><strong>{j.title}</strong><span>{j.location} · {j.salaryRange||"Salary not specified"}</span></div><button className="text-link" onClick={()=>onApplicants(j.id)}>Review applicants →</button></div>):<EmptyState title="No vacancies yet" text="Create your first vacancy to start receiving student applications."/>}</section>
    :<section className="two-col"><div className="panel"><div className="panel-heading"><div><span className="eyebrow">STUDENT PIPELINE</span><h3>Registry snapshot</h3></div></div><div className="big-number">{registry.length}<small>approved students</small></div><p className="muted">Student access is tied to an approved student number and verified university email.</p></div><div className="panel"><div className="panel-heading"><div><span className="eyebrow">PORTAL ACCESS</span><h3>Account distribution</h3></div></div>{["STUDENT","RECRUITER","PLACEMENT_OFFICER"].map(roleName=><div className="distribution-row" key={roleName}><span>{roleName.replaceAll("_"," ")}</span><strong>{portalUsers.filter(u=>u.role===roleName).length}</strong></div>)}</div></section>}
  </div>;
}

function greeting(){const hour=new Date().getHours();return hour<12?"Good morning":hour<17?"Good afternoon":"Good evening";}

function StatCard({label,value,hint,icon}:{label:string;value:string;hint:string;icon:string}) {
  return <div className="stat-card"><div className="stat-top"><span>{label}</span><span className="stat-icon">{icon}</span></div><strong>{value}</strong><small>{hint}</small></div>;
}

function StudentOpportunities({jobs,applications,onApply}:{jobs:Job[];applications:Application[];onApply:(id:number)=>void}) {
  const [search,setSearch]=useState("");const [city,setCity]=useState("All locations");
  const filtered=jobs.filter(j=>(`${j.title} ${j.company} ${j.location}`.toLowerCase().includes(search.toLowerCase()))&&(city==="All locations"||j.location.toLowerCase().includes(city.toLowerCase())));
  const cities=Array.from(new Set(jobs.map(j=>j.location)));
  return <div className="stack-lg"><div className="filter-bar"><label className="search-field"><span>⌕</span><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search roles, companies or skills"/></label><select value={city} onChange={e=>setCity(e.target.value)}><option>All locations</option>{cities.map(c=><option key={c}>{c}</option>)}</select><span className="result-count">{filtered.length} roles found</span></div><JobList jobs={filtered} applications={applications} onApply={onApply}/></div>;
}

function JobList({jobs,applications,onApply}:{jobs:Job[];applications:Application[];onApply:(id:number)=>void}) {
  if(!jobs.length)return <EmptyState title="No opportunities found" text="There are no matching active vacancies right now. Check back soon." />;
  return <div className="job-grid">{jobs.map(job=>{const applied=applications.some(a=>a.jobId===job.id);return <article className="job-card" key={job.id}><div className="job-card-top"><div className="company-icon">{job.company.slice(0,1).toUpperCase()}</div><span className="status-pill">{job.active?"Accepting applications":"Closed"}</span></div><h3>{job.title}</h3><p className="company-name">{job.company}</p><div className="job-meta"><span>⌖ {job.location}</span><span>◷ {new Date(job.createdAt).toLocaleDateString()}</span></div>{job.salaryRange&&<div className="salary-tag">{job.salaryRange}</div>}<p className="job-description">{job.description}</p><button className={`button ${applied?"secondary":"primary"} full`} onClick={()=>onApply(job.id)} disabled={applied||!job.active}>{applied?"Application submitted":"Apply for this role"}</button></article>;})}</div>;
}

function StudentApplications({applications,onWithdraw}:{applications:Application[];onWithdraw:(id:number)=>void}) {
  const [expanded,setExpanded]=useState<number|null>(null);
  const [history,setHistory]=useState<Record<number,ApplicationStatusHistory[]>>({});
  const [loading,setLoading]=useState<number|null>(null);
  const [historyError,setHistoryError]=useState("");
  const toggleHistory=async(id:number)=>{
    if(expanded===id){setExpanded(null);return;}
    setExpanded(id);setHistoryError("");
    if(history[id])return;
    setLoading(id);
    try{const rows=await api<ApplicationStatusHistory[]>(`/api/v1/applications/${id}/history`);setHistory(previous=>({...previous,[id]:rows}));}
    catch(e){setHistoryError(messageOf(e));}
    finally{setLoading(null);}
  };
  return <section className="panel"><div className="panel-heading"><div><span className="eyebrow">YOUR PLACEMENT JOURNEY</span><h3>Application tracker</h3></div><span className="count-pill">{applications.length} total</span></div>
    {applications.length?<div className="table-wrap"><table><thead><tr><th>POSITION</th><th>COMPANY</th><th>APPLIED ON</th><th>STATUS</th><th>ACTIONS</th></tr></thead><tbody>{applications.map(a=><React.Fragment key={a.id}>
      <tr><td><strong>{a.jobTitle}</strong></td><td>{a.company}</td><td>{new Date(a.appliedAt).toLocaleDateString()}</td><td><span className={`application-status ${a.status.toLowerCase()}`}>{a.status.replaceAll("_"," ")}</span></td>
        <td><div className="inline-actions"><button className="text-link" onClick={()=>void toggleHistory(a.id)}>{expanded===a.id?"Hide history":"View history"}</button>{a.status==="APPLIED"&&<button className="text-link danger-text" onClick={()=>onWithdraw(a.id)}>Withdraw</button>}</div></td></tr>
      {expanded===a.id&&<tr><td colSpan={5}><div className="history-panel">{loading===a.id?<span className="muted">Loading history…</span>:historyError?<span className="eligibility-warning">{historyError}</span>:<div className="history-timeline">{(history[a.id]||[]).map(item=><div className="history-item" key={item.id}><span className="history-dot"/><div><strong>{item.toStatus.replaceAll("_"," ")}</strong><small>{item.note}</small><time>{new Date(item.changedAt).toLocaleString("en-IN",{timeZone:"Asia/Kolkata"})} IST</time></div></div>)}</div>}</div></td></tr>}
    </React.Fragment>)}</tbody></table></div>:<EmptyState title="No applications yet" text="Once you apply to an opportunity, you can follow each stage here."/>}
  </section>;
}

function StudentProfile({profile,user,linked,onLinkGoogle,onLinkPhone}:{profile:Candidate|null;user:User;linked:Set<string>;onLinkGoogle:()=>void;onLinkPhone:()=>void}) {
  return <div className="two-col"><section className="panel"><span className="eyebrow">STUDENT PROFILE</span><h3>Personal details</h3><div className="profile-hero"><div className="large-avatar">{(profile?.fullName||user.displayName||"S").slice(0,1)}</div><div><h2>{profile?.fullName||user.displayName}</h2><p>{profile?.email||user.email}</p></div></div><div className="detail-list"><Detail label="University" value="SR University"/><Detail label="Graduation year" value={profile?.graduationYear?.toString()||"Not provided"}/><Detail label="Mobile number" value={profile?.phone||user.phoneNumber||"Not linked"}/><Detail label="Student number" value="Verified against university registry"/></div></section><section className="panel"><span className="eyebrow">ACCOUNT SECURITY</span><h3>Sign-in methods</h3><p className="muted">Keep Google and mobile sign-in linked to the same account so your placement profile stays in one place.</p><div className="provider-row"><div><strong>Google</strong><span>{linked.has("google.com")?"Connected":"Not connected"}</span></div><button className="button secondary" disabled={linked.has("google.com")} onClick={onLinkGoogle}>{linked.has("google.com")?"Linked":"Link Google"}</button></div><div className="provider-row"><div><strong>Mobile number</strong><span>{linked.has("phone")?"Connected":"Not connected"}</span></div><button className="button secondary" disabled={linked.has("phone")} onClick={onLinkPhone}>{linked.has("phone")?"Linked":"Link phone"}</button></div><p className="fine-print">Firebase links providers to one UID. Do not create a second account to add another sign-in method.</p></section></div>;
}

function Detail({label,value}:{label:string;value:string}){return <div className="detail-row"><span>{label}</span><strong>{value}</strong></div>;}

function LinkPhone({phone,setPhone,otp,setOtp,hasConfirmation,busy,error,notice,onSend,onVerify,onCancel}:{phone:string;setPhone:(s:string)=>void;otp:string;setOtp:(s:string)=>void;hasConfirmation:boolean;busy:boolean;error:string;notice:string;onSend:()=>void;onVerify:()=>void;onCancel:()=>void}) {
  return <div className="panel narrow-panel"><span className="eyebrow">ACCOUNT SECURITY</span><h3>Link a mobile number</h3><p className="muted">The verified phone will be added to your current Firebase identity, not a separate portal account.</p>{!hasConfirmation?<div className="stack"><label>Mobile number in international format<input value={phone} onChange={e=>setPhone(e.target.value)} placeholder="+919876543210"/></label><button className="button primary" disabled={busy||phone.trim().length<8} onClick={onSend}>Send verification code</button></div>:<div className="stack"><label>SMS verification code<input value={otp} onChange={e=>setOtp(e.target.value)} maxLength={6} inputMode="numeric"/></label><button className="button primary" disabled={busy||otp.length<6} onClick={onVerify}>Verify & link number</button><button className="text-button" onClick={onCancel}>Cancel</button></div>}<Notice error={error} notice={notice}/><div id="link-recaptcha-container"/></div>;
}

function RecruiterJobs({jobs,onCreate,onApplicants,onClose}:{jobs:Job[];onCreate:()=>void;onApplicants:(id:number)=>void;onClose:(id:number)=>void}) {
  return <section className="panel"><div className="panel-heading"><div><span className="eyebrow">COMPANY RECRUITMENT</span><h3>Vacancies managed by your company</h3></div><button className="button primary" onClick={onCreate}>＋ New vacancy</button></div>{jobs.length?<div className="table-wrap"><table><thead><tr><th>ROLE</th><th>LOCATION</th><th>PACKAGE</th><th>STATUS</th><th>ACTIONS</th></tr></thead><tbody>{jobs.map(j=><tr key={j.id}><td><strong>{j.title}</strong><small className="table-sub">{j.company}</small></td><td>{j.location}</td><td>{j.salaryRange||"—"}</td><td><span className={`application-status ${j.active?"shortlisted":"rejected"}`}>{j.active?"OPEN":"CLOSED"}</span></td><td><div className="inline-actions"><button className="text-link" onClick={()=>onApplicants(j.id)}>Applicants</button>{j.active&&<button className="text-link danger-text" onClick={()=>onClose(j.id)}>Close</button>}</div></td></tr>)}</tbody></table></div>:<EmptyState title="No vacancies posted" text="Create a role to begin receiving applications from eligible students."/>}</section>;
}

function CreateJob({form,setForm,onSubmit,busy,company}:{form:{title:string;location:string;description:string;salaryRange:string};setForm:(f:{title:string;location:string;description:string;salaryRange:string})=>void;onSubmit:(e:FormEvent)=>void;busy:boolean;company:string}) {
  const update=(key:keyof typeof form,value:string)=>setForm({...form,[key]:value});
  return <form className="panel form-panel" onSubmit={onSubmit}><span className="eyebrow">NEW OPPORTUNITY</span><h3>Publish a vacancy</h3><p className="muted">The vacancy will be published under your approved company profile: <strong>{company}</strong>.</p><div className="form-grid"><label>Job title<input required maxLength={120} value={form.title} onChange={e=>update("title",e.target.value)} placeholder="e.g. Graduate Software Engineer"/></label><label>Location<input required maxLength={120} value={form.location} onChange={e=>update("location",e.target.value)} placeholder="Hyderabad"/></label><label>Salary / package<input maxLength={100} value={form.salaryRange} onChange={e=>update("salaryRange",e.target.value)} placeholder="e.g. 5–7 LPA"/></label><label className="span-two">Role description<textarea required maxLength={4000} rows={5} value={form.description} onChange={e=>update("description",e.target.value)} placeholder="Responsibilities, skills, eligibility and application instructions…"/></label></div><div className="form-actions"><button className="button primary" disabled={busy||!form.title||!form.description}>{busy?"Publishing…":"Publish vacancy"}</button></div></form>;
}

function Applicants({applications,jobs,selectedJob,onSelect,onStatus}:{applications:Application[];jobs:Job[];selectedJob:number|null;onSelect:(id:number)=>void;onStatus:(id:number,status:string)=>void}) {
  return <section className="panel"><div className="panel-heading"><div><span className="eyebrow">CANDIDATE PIPELINE</span><h3>Review applicants</h3></div><select value={selectedJob??""} onChange={e=>onSelect(Number(e.target.value))}><option value="">Select a vacancy</option>{jobs.map(j=><option key={j.id} value={j.id}>{j.title}</option>)}</select></div>{selectedJob===null?<EmptyState title="Choose a vacancy" text="Select one of your vacancies to review its applicant list."/>:applications.length?<div className="table-wrap"><table><thead><tr><th>STUDENT</th><th>POSITION</th><th>APPLIED</th><th>STATUS</th><th>UPDATE</th></tr></thead><tbody>{applications.map(a=><tr key={a.id}><td><strong>{a.candidateName}</strong></td><td>{a.jobTitle}</td><td>{new Date(a.appliedAt).toLocaleDateString()}</td><td><span className="application-status">{a.status.replaceAll("_"," ")}</span></td><td><select defaultValue="" onChange={e=>{if(e.target.value)onStatus(a.id,e.target.value);}}><option value="">Change status</option>{allowedNext(a.status).map(s=><option key={s} value={s}>{s.replaceAll("_"," ")}</option>)}</select></td></tr>)}</tbody></table></div>:<EmptyState title="No applicants yet" text="Applicants will appear here after students apply for this vacancy."/>}</section>;
}

function allowedNext(status:string){const map:Record<string,string[]>={APPLIED:["UNDER_REVIEW","REJECTED"],UNDER_REVIEW:["SHORTLISTED","REJECTED"],SHORTLISTED:["HIRED","REJECTED"]};return map[status]||[];}

function StudentRegistry({registry,form,setForm,onSubmit,busy}:{registry:RegistryEntry[];form:{studentNumber:string;fullName:string;universityEmail:string;graduationYear:string};setForm:(f:{studentNumber:string;fullName:string;universityEmail:string;graduationYear:string})=>void;onSubmit:(e:FormEvent)=>void;busy:boolean}) {
  const update=(key:keyof typeof form,value:string)=>setForm({...form,[key]:value});
  return <div className="stack-lg"><form className="panel" onSubmit={onSubmit}><div className="panel-heading"><div><span className="eyebrow">ACCESS CONTROL</span><h3>Add an approved student</h3></div></div><div className="form-grid compact-grid"><label>Student number<input required value={form.studentNumber} onChange={e=>update("studentNumber",e.target.value)}/></label><label>Full name<input required value={form.fullName} onChange={e=>update("fullName",e.target.value)}/></label><label>University email<input type="email" required value={form.universityEmail} onChange={e=>update("universityEmail",e.target.value)}/></label><label>Graduation year<input type="number" required min={2000} max={2100} value={form.graduationYear} onChange={e=>update("graduationYear",e.target.value)}/></label></div><div className="form-actions"><button className="button primary" disabled={busy}>Add to approved list</button></div></form><section className="panel"><div className="panel-heading"><div><span className="eyebrow">ELIGIBLE REGISTRY</span><h3>SRU student records</h3></div><span className="count-pill">{registry.length} records</span></div>{registry.length?<div className="table-wrap"><table><thead><tr><th>STUDENT</th><th>STUDENT NUMBER</th><th>GRADUATION</th><th>CLAIM STATUS</th></tr></thead><tbody>{registry.map(s=><tr key={s.id}><td><strong>{s.fullName}</strong><small className="table-sub">{s.universityEmail}</small></td><td>{s.studentNumber}</td><td>{s.graduationYear}</td><td><span className={`application-status ${s.claimed?"shortlisted":"applied"}`}>{s.claimed?"CLAIMED":"AVAILABLE"}</span></td></tr>)}</tbody></table></div>:<EmptyState title="Registry is empty" text="Add approved university records before students can activate profiles."/>}</section></div>;
}

function PortalUsers({users,form,setForm,onSubmit,busy}:{users:PortalUser[];form:{firebaseUid:string;email:string;displayName:string;companyName:string};setForm:(f:{firebaseUid:string;email:string;displayName:string;companyName:string})=>void;onSubmit:(e:FormEvent)=>void;busy:boolean}) {
  const update=(key:keyof typeof form,value:string)=>setForm({...form,[key]:value});
  return <div className="stack-lg"><form className="panel" onSubmit={onSubmit}><div className="panel-heading"><div><span className="eyebrow">COMPANY ACCESS</span><h3>Provision a recruiter</h3></div></div><div className="form-grid compact-grid"><label>Firebase user ID<input required value={form.firebaseUid} onChange={e=>update("firebaseUid",e.target.value)} placeholder="UID from authenticated Firebase user"/></label><label>Recruiter email<input type="email" required value={form.email} onChange={e=>update("email",e.target.value)}/></label><label>Display name<input required value={form.displayName} onChange={e=>update("displayName",e.target.value)}/></label><label>Approved company<input required value={form.companyName} onChange={e=>update("companyName",e.target.value)}/></label></div><div className="form-actions"><button className="button primary" disabled={busy}>Grant recruiter access</button></div><p className="fine-print">Only provision a UID after confirming that it belongs to the intended Firebase account.</p></form><section className="panel"><div className="panel-heading"><div><span className="eyebrow">ACCESS DIRECTORY</span><h3>Portal accounts</h3></div><span className="count-pill">{users.length} accounts</span></div>{users.length?<div className="table-wrap"><table><thead><tr><th>ACCOUNT</th><th>ROLE</th><th>COMPANY</th><th>STATUS</th></tr></thead><tbody>{users.map(u=><tr key={u.id}><td><strong>{u.displayName}</strong><small className="table-sub">{u.email}</small></td><td>{u.role.replaceAll("_"," ")}</td><td>{u.companyName||"—"}</td><td><span className={`application-status ${u.active?"shortlisted":"rejected"}`}>{u.active?"ACTIVE":"DISABLED"}</span></td></tr>)}</tbody></table></div>:<EmptyState title="No portal accounts yet" text="Registered students and provisioned recruiters will appear here."/>}</section></div>;
}

function AdminJobs({jobs}:{jobs:Job[]}) {
  return <section className="panel"><div className="panel-heading"><div><span className="eyebrow">CAMPUS RECRUITMENT</span><h3>All vacancies</h3></div><span className="count-pill">{jobs.length} roles</span></div>{jobs.length?<div className="table-wrap"><table><thead><tr><th>ROLE</th><th>COMPANY</th><th>LOCATION</th><th>PACKAGE</th><th>STATUS</th></tr></thead><tbody>{jobs.map(j=><tr key={j.id}><td><strong>{j.title}</strong></td><td>{j.company}</td><td>{j.location}</td><td>{j.salaryRange||"—"}</td><td>{j.active?"OPEN":"CLOSED"}</td></tr>)}</tbody></table></div>:<EmptyState title="No vacancies yet" text="Published vacancies will appear here."/>}</section>;
}

function EmptyState({title,text}:{title:string;text:string}){return <div className="empty-state"><div className="empty-icon">✧</div><strong>{title}</strong><p>{text}</p></div>;}
