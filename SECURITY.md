# Security Policy

## Supported versions

This is a small project. Security fixes are provided on a best-effort basis for the latest version on the default branch.

## Reporting a vulnerability

Please **do not** open a public issue for a suspected security vulnerability.

Instead, report it privately to the maintainer using GitHub's private vulnerability reporting (Security tab) if enabled. If private reporting is not available, contact the repository owner directly and include:

- A clear description of the issue
- Steps to reproduce
- Affected Android version/device details
- Potential impact
- Any suggested fix

You can expect an initial acknowledgement as soon as practical.

## Security notes for this app

EverFresh uses Android Device Admin / Device Owner APIs to request a device reboot. This is sensitive device-management functionality.

- Use only on devices you own or are authorized to manage.
- Do not deploy to personal/production devices without understanding the impact.
- Test provisioning and reboot behavior on dedicated devices.
