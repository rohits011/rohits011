// Minimal OpenAI-compatible chat-completions stub for the e2e smoke test. Deterministic, offline.
// - "ping" → "OK" (provider connection test)
// - model "stub-small" → a résumé extraction for the fixture, plus two fabricated items that grounding must drop
// - model "stub-large" → a polish result that echoes each bullet; the first one gets an invented number that the fact
//   guard must reject
const http = require('http');
const port = Number(process.argv[2] || 18081);
const seen = [];

const extraction = {
  contact: { fullName: 'Priya Sharma', email: 'priya.sharma@example.test', phone: '+91 98765 43210', location: 'Bengaluru, India' },
  headline: 'Senior Backend Engineer',
  summary: 'Backend engineer with 7 years of experience building payment and payroll platforms in Java.',
  links: [{ kind: 'linkedin', url: 'linkedin.com/in/priya-sharma-test' }, { kind: 'github', url: 'github.com/priyatest' }],
  employments: [
    {
      company: 'Finly Payments', title: 'Senior Software Engineer', location: 'Bengaluru, India', employmentType: null,
      start: '2021-01', end: null, current: true, evidence: 'Senior Software Engineer | Finly Payments | Bengaluru, India',
      achievements: [
        { text: 'Designed an event-driven settlement service on Kafka and Spring Boot handling 2M events/day.', kind: 'architecture' },
        { text: 'Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.', kind: 'achievement' },
        { text: 'Mentored 4 engineers and led design reviews for the payments team.', kind: 'leadership' },
        { text: 'Increased company revenue by 40% in one quarter.', kind: 'achievement' }, // fabricated: must be dropped
      ],
    },
    {
      company: 'Ledgerly', title: 'Software Engineer', location: null, employmentType: null, start: '2018-07', end: '2020-12',
      current: false, evidence: 'Software Engineer — Ledgerly',
      achievements: [
        { text: 'Built REST APIs in Java 11 with PostgreSQL for invoicing, used by 300 business customers across India.', kind: 'achievement' },
        { text: 'Migrated deployments to Docker and Kubernetes.', kind: 'responsibility' },
      ],
    },
  ],
  educations: [{
    institution: 'National Institute of Technology Trichy', degree: 'B.Tech', field: 'Computer Science', start: '2014', end: '2018',
    grade: null, evidence: 'B.Tech in Computer Science, National Institute of Technology Trichy, 2014 – 2018',
  }],
  skills: ['Java', 'Python', 'SQL', 'Go', 'Spring Boot', 'Hibernate', 'AWS', 'Docker', 'Kubernetes', 'Terraform', 'Rust'], // Rust: fabricated
  certifications: [{
    name: 'AWS Certified Solutions Architect – Associate', issuer: 'Amazon Web Services', issuedOn: '2022', expiresOn: null,
    evidence: 'AWS Certified Solutions Architect – Associate, Amazon Web Services, 2022',
  }],
  projects: [{
    name: 'Open Ledger', role: null, description: null, url: 'github.com/priyatest/open-ledger',
    highlights: ['Double-entry bookkeeping library in Kotlin with 1,200 GitHub stars.'], evidence: 'Open Ledger | github.com/priyatest/open-ledger',
  }],
};

function polish(prompt) {
  const section = prompt.split('BULLETS (rewrite each one):')[1] ?? '';
  const bullets = [];
  for (const line of section.split('\n')) {
    const m = /^(F\d+): (.+?)(?:\s{3}\[role: .*\])?$/.exec(line.trim());
    if (!m) continue;
    const text = bullets.length === 0 ? m[2].replace(/\.$/, '') + ' for 50 banks.' : m[2]; // first one: invented number
    bullets.push({ factIds: [m[1]], text });
  }
  return { summary: null, bullets };
}

http.createServer((req, res) => {
  let body = '';
  req.on('data', c => (body += c));
  req.on('end', () => {
    if (req.method === 'GET' && req.url === '/health') { res.writeHead(200).end('ok'); return; }
    if (req.method !== 'POST' || !req.url.endsWith('/chat/completions')) { res.writeHead(404).end(); return; }
    const r = JSON.parse(body);
    const prompt = r.messages.map(m => m.content).join('\n');
    seen.push({ model: r.model, auth: req.headers.authorization ? 'present' : 'missing' });
    let content;
    if (r.messages[r.messages.length - 1].content === 'ping') content = 'OK';
    else if (r.model === 'stub-small') content = JSON.stringify(extraction);
    else content = JSON.stringify(polish(prompt));
    res.writeHead(200, { 'content-type': 'application/json' });
    res.end(JSON.stringify({
      id: 'stub-' + seen.length, object: 'chat.completion', created: Math.floor(Date.now() / 1000), model: r.model,
      choices: [{ index: 0, message: { role: 'assistant', content }, finish_reason: 'stop' }],
      usage: { prompt_tokens: Math.ceil(prompt.length / 4), completion_tokens: Math.ceil(content.length / 4), total_tokens: 0 },
    }));
  });
}).listen(port, process.env.STUB_HOST ?? '127.0.0.1', () => console.log(`stub AI listening on ${port}`));
