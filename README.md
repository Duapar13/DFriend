# DFriend

**Liste d'amis persistante**, avec notifications de connexion et
déconnexion. Distinct des messages privés — déjà gérés par
[DChat](../DChat) (`/r`, ignore-list) — DFriend ne fait que suivre *qui*
est ton ami et te prévenir quand il se connecte, il ne touche pas au chat.

## Fonctionnalités

- **`/friend add <joueur>`** : envoie une demande d'ami (expire après
  60s par défaut).
- **`/friend accept`** / **`/friend deny`**.
- **`/friend remove <joueur>`** : retire un ami (l'amitié est
  symétrique, retirée des deux côtés).
- **`/friend list`** : tes amis, avec statut en ligne/hors-ligne.
- **Notifications automatiques** : un message discret à chaque
  connexion/déconnexion d'un de tes amis, à qui est en ligne pour le
  recevoir.
- Persisté (YAML local ou MySQL) — contrairement à la plupart des états
  sociaux de l'écosystème (DParty, DTrade...), une amitié est censée
  durer, elle est donc réellement sauvegardée.

## Intégration DAPI

DFriend **ne consomme ni ne fournit aucun service DAPI**
(`softdepend: [DAPI]` juste pour apparaître dans `/dapi list`).

## Commandes

| Commande | Description |
|---|---|
| `/friend add <joueur>` | Envoie une demande d'ami. |
| `/friend accept` | Accepte la demande en attente. |
| `/friend deny` | Refuse la demande en attente. |
| `/friend remove <joueur>` | Retire un ami. |
| `/friend list` | Ta liste d'amis. |

## Permissions

| Permission | Défaut | Description |
|---|---|---|
| `dfriend.use` | `true` | Gérer sa liste d'amis. |

## Configuration (`config.yml`)

```yaml
storage:
  type: local   # local ou mysql

friend:
  request-timeout-seconds: 60
```

## Compiler le projet

Dépend de l'API Spigot 26.1.2 et, en `provided`, de DAPI :

```
cd ../DAPI && mvn install
cd ../DFriend && mvn clean package
```

Voir [`libs/README.md`](libs/README.md) pour la mise en place de l'API Spigot.

## Roadmap / idées d'extension

- `FriendService` (DAPI) exposant `areFriends(a, b)`, si un futur
  plugin veut par exemple exempter les amis d'une mécanique PvP.

## Licence

MIT — voir [`LICENSE`](LICENSE).
