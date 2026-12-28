# BreachShield severity rubric (v1)

Severity = how much harm the exposure could cause the person whose record is in the breach.
Structure follows the idea in ENISA's 2013 breach-severity recommendations (severity grows with
how sensitive the data is and how easily it can be used against the person) and NIST SP 800-122's
low / moderate / high PII impact levels. The four levels and the thresholds below are this
project's own adaptation, not a published standard.

| Level | Meaning | Typical content |
|---|---|---|
| 1 Low | Public or low-sensitivity profile data, or well-protected credentials | email, username, name, IP, gender; passwords only as bcrypt/argon2 |
| 2 Moderate | Contact or location data that enables phishing or stalking, or crackable credentials with little else | phone, home address, date of birth; salted MD5/SHA-1 or unknown-type password hashes |
| 3 High | Credentials usable for account takeover together with identity data, partial financial data, or a sensitive-context service | plaintext or unsalted passwords + contact data; partial card numbers; private messages; adult/dating site membership |
| 4 Severe | Data that enables identity theft or serious personal harm | government ID, passport, bank account, full card number, health data, sexual orientation, religion; plaintext passwords with any of these |

Rules used while rating:
* Password storage read from the breach description counts: plaintext and unsalted fast hashes are usable now; bcrypt/argon2/scrypt are not.
* If the description does not say how passwords were stored, treat as a weak-salted hash (level 2 effect), not plaintext.
* Breach size (number of accounts) is NOT used: the score is about harm to one person.
* Ratings were made WITHOUT looking at the old rubric score.
