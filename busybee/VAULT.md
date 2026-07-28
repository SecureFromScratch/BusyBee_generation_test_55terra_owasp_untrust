# Vault Configuration Reference

This workspace may be run inside Docker while a local HashiCorp Vault Community dev server runs on the host/WSL side.

## Docker-Reachable Vault Address

Inside Docker, do not use `127.0.0.1` for a Vault process running outside the container. Use:

```properties
busybee.secrets.vault.uri=http://192.168.48.1:8200
busybee.secrets.vault.token=${VAULT_TOKEN:root}
busybee.secrets.vault.mount=secret
```

Equivalent environment values:

```bash
VAULT_ADDR=http://192.168.48.1:8200
VAULT_TOKEN=root
BUSYBEE_SECRETS_VAULT_URI=http://192.168.48.1:8200
BUSYBEE_SECRETS_VAULT_TOKEN=root
BUSYBEE_SECRETS_VAULT_MOUNT=secret
```

## Host-Side Local Dev Defaults

For a BusyBee server running directly on the host/WSL side, the corresponding local address is:

```properties
busybee.secrets.vault.uri=http://192.168.48.1:8200
busybee.secrets.vault.token=${VAULT_TOKEN:root}
busybee.secrets.vault.mount=secret
```

## Expected Dev Vault Shape

- KV secrets engine: version 2
- mount path: `secret`
- development token: `root`, unless overridden
- example secret paths may be application-defined under the `secret` mount

## Starting The Local Dev Server

The sibling `hashicorp` folder contains helper scripts for running a local Vault dev server. The server must listen on an address reachable by Docker, such as `0.0.0.0:8200`, if containers need to access it.
