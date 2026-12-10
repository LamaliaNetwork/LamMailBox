## Version 1.7.6

- Fixed scheduled mail never being delivered.
- Fixed mail being claimable more than once, which could duplicate its items and rewards.
- Fixed expired mail staying claimable until the hourly cleanup.
- Admins viewing another player's mailbox can no longer claim that player's mail.
- Items in an unsent mail are now given back when the player leaves, the server stops or the plugin reloads.
- Fixed reopening "Add Items" losing a stack when the mail has 19 or more.
- Sending is now all or nothing: if the mail can't be saved, it isn't sent and the draft keeps its items. New message `send-failed`, added to existing configs automatically.
- A storage error while claiming no longer hands out the items.
- YAML storage: new-mail notifications and the mailbox limit now ignore name case and skip expired mail.

## Version 1.7.5

- Fixed mail with attachments showing "Mark as read" instead of "Claim items".
- Restored the item stack count on the compose screen.

## Version 1.7.4

- Fixed the receiver select screen showing "Message not found" after typing a player name.
- Fixed the page indicator button potentially showing "Message not found" instead of the page number.
- Config updates now restore any missing options from the defaults, not just messages.

## Version 1.7.2

- Fixed the Command Items button showing "Message not found" instead of its name.
- Fixed scheduled delivery and expiry times showing `%schedule_time%` text instead of the real time (or "Not set").
- Fixed the current message preview disappearing while composing mail.
