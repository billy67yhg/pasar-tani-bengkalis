# Security notes

The Firebase rules in this repository are example configuration, have not been independently verified, and must not be assumed secure for production. In particular, `firestore.rules` currently allows unauthenticated reads of several collections and grants broad write access to legacy/B2B collections to any authenticated user. Review and test all Firestore and Storage rules against the application's data model and least-privilege requirements before deployment. Do not deploy these rules to a production project without that review. Enable Firebase App Check and use server-side authorization for privileged operations.

Never commit Firebase service-account credentials, private keys, passwords, signing keys, or a real `google-services.json`. The example profile data in source is synthetic only; `.invalid` email addresses are nonfunctional and no demo passwords are provided.
