/**
 * Plain-language "what to do" steps, chosen by the kinds of data a breach exposed.
 * General guidance, not legal advice. Order = priority (most urgent first).
 */
const { canonicalize } = require('./severityModel');

const RULES = [
  { id: 'card', test: (s) => s.has('Credit cards') || s.has('Credit card CVV') || s.has('Partial credit card data') || s.has('PINs'),
    title: 'Contact your bank about the exposed card or account details',
    body: 'Ask the bank to block and replace the card, and turn on transaction alerts. Check the last few months of statements for charges you do not recognise.' },
  { id: 'bank', test: (s) => s.has('Bank account numbers'),
    title: 'Watch your bank account for unauthorised debits',
    body: 'Tell your bank the account number was exposed, set up alerts, and be wary of anyone who calls claiming to be from the bank.' },
  { id: 'govid', test: (s) => s.has('Government issued IDs') || s.has('Passport numbers') || s.has('Social security numbers') || s.has("Driver's licenses"),
    title: 'Treat your ID number as compromised',
    body: 'If it is your Aadhaar, lock your biometrics through the UIDAI site or the mAadhaar app. Check for loans or SIM cards opened in your name, and report fraud at cybercrime.gov.in or on 1930.' },
  { id: 'pw-plain', test: (s, p) => s.has('Passwords') && (p === 'plaintext' || p === 'unsalted_fast'),
    title: 'Change this password everywhere you used it, today',
    body: 'These passwords were stored in a form that is easy to read or crack, so assume attackers have it. Use a different password for every site and turn on two-step verification.' },
  { id: 'pw', test: (s) => s.has('Passwords'),
    title: 'Change the password and turn on two-step verification',
    body: 'Change it on the leaked account and on any account that shares it. A password manager makes unique passwords easy.' },
  { id: 'health', test: (s) => s.has('Personal health data') || s.has('HIV statuses') || s.has('Health insurance information') || s.has('Sexual orientations') || s.has('Religions') || s.has('Sexual fetishes'),
    title: 'Be ready for blackmail or targeted scams',
    body: 'Do not pay anyone who threatens to publish this. Keep the messages, do not reply, and report it at cybercrime.gov.in.' },
  { id: 'messages', test: (s) => s.has('Private messages') || s.has('Chat logs') || s.has('Email messages') || s.has('SMS messages'),
    title: 'Assume private messages may be read',
    body: 'Avoid reusing anything sensitive that appeared in those messages, such as codes or personal details, and tell people you wrote to if they could be affected.' },
  { id: 'phone', test: (s) => s.has('Phone numbers'),
    title: 'Expect scam calls and texts',
    body: 'Never share a one-time code with a caller. Ask your mobile operator about protection against SIM swaps, and check the connections issued in your name on the Sanchar Saathi portal.' },
  { id: 'pii', test: (s) => s.has('Dates of birth') || s.has('Physical addresses'),
    title: 'Look out for identity misuse',
    body: 'Your date of birth and address cannot be changed, so scammers can reuse them. Check your credit report now and then for accounts you did not open.' },
  { id: 'email', test: (s) => s.has('Email addresses') || s.has('Names'),
    title: 'Be careful with messages that mention this breach',
    body: 'Scammers reuse leaked details to sound convincing. Do not click links or share codes, even if the sender knows your name.' },
];

function adviceFor(classes = [], opts = {}) {
  const set = new Set((classes || []).map(canonicalize).filter(Boolean));
  const out = [];
  for (const r of RULES) {
    if (r.id === 'pw' && out.some((o) => o.id === 'pw-plain')) continue; // do not repeat
    if (r.test(set, opts.pwStorage)) out.push({ id: r.id, title: r.title, body: r.body });
  }
  if (!out.length) out.push({ id: 'default', title: 'No action is needed beyond normal care', body: 'Keep your passwords unique and be cautious with unexpected messages.' });
  return out.slice(0, 5);
}

module.exports = { adviceFor };
