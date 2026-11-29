# DS Forever bridge protocol, v1

This is the contract between the Thor app (S2: `BridgeLog`, pairing) and **DS Forever
Desktop's bridge** (S3). Video, audio, the controller and the keyboard are NOT here. They
are Moonlight's own protocol to the bundled Sunshine.

**History.** S2 proposed a first draft on 2026-10-23 in the morning: wss on 47900, the
code sent in `pair`, raw WCB1 `lines`. By that date S3 had already built the bridge
(E:/dsf-wt-desktop, `desktop/src/DsfDesktop.Core/Bridge/BridgeServer.cs`, uncommitted
when read on 10-23). S3's bridge has better pairing:

- The code never crosses the network.
- Sunshine's PIN API takes exactly 4 digits, so the bridge makes a separate Moonlight
  PIN.

**S2 adopted S3's wire format.** This file describes that format as the Thor speaks it.
S2-only additions are marked *(Thor extra)*. They are optional for the bridge. Section 9
lists the open points.

## 1. Finding the PC

| What | Who | mDNS |
|---|---|---|
| Sunshine | bundled Sunshine (already) | `_nvstream._tcp.local.`, port 47989 |
| The bridge | Desktop | `<PC>._dsforever._tcp.local.`, SRV port = the bridge port (default **48210**) |

- `_dsforever._tcp` TXT (Desktop v1): `proto=1`, `id=<Desktop's host id>`, `pc=<PC name>`, `sunshine=<Sunshine's http port>`, `ver`.
  *(Thor extra, optional:)* `tls=1` + `fp=<sha-256 of the bridge certificate, hex>` for a wss bridge; `sid=<Sunshine's uniqueid>`.
- The Thor merges the two adverts by IPv4 address. Desktop's `sunshine` port makes a PC streamable even if the Thor missed its
  `_nvstream` advert. The Thor remembers the paired PC's address and follows it when the same `id` shows up at a new address
  (DHCP). It tries the remembered address when mDNS finds nothing.
- `GET /v1/info` (plain HTTP on the bridge port) answers the same JSON as the welcome's info. *(issue #414)* When the stored bridge
  port answers nowhere and mDNS is silent, the Thor asks `/v1/info` on Desktop's other ports (48210-48219). It uses one only when
  its `host_id` is the paired Desktop's. A `_dsforever` advert of the paired Desktop (its `id`) on another port is followed too.

## 2. Transport

- **WebSocket** (RFC 6455, text frames, no extensions) at `ws://<pc>:<port>/v1/ws`. The Thor sends no `Origin` header. The bridge
  accepts only native clients and its own loopback test page.
- One JSON object per text frame, typed by `t`. Both sides ignore unknown types and fields.
- Keep-alive: the bridge pings every 15 s. The Thor answers pongs and pings when it has sent nothing for 15 s. The Thor treats
  30 s with no frame at all as a lost connection.
- *(Thor extra)* The Thor can also speak `wss://` pinned to a certificate fingerprint (trust on first use at pairing), if a later
  Desktop offers it (`tls=1` in the TXT). This is not used with Desktop v1.

## 3. Pairing (the code is shown on the PC, typed on the Thor)

1. Thor → `{"t":"pair_hello","proto":1,"device_id":"<id>","name":"AYN Thor","stream":true}`
   (`device_id`: 32 lower-case hex, made once per app install.)
2. Bridge → `{"t":"pair_challenge","nonce":"<hex>","attempts_left":5,"locked":false}`. `locked` means too many wrong codes:
   Desktop's Refresh is needed, and the Thor says so.
3. Thor → `{"t":"pair_proof","proof":"<hex>"}` with **proof = HMAC-SHA256(key = the 6-digit code, msg = "dsf-pair-v1|" + nonce + "|" +
   device_id)**, lower-case hex. The code itself never crosses the network.
4. Bridge →
   - right: `{"t":"pair_ok","device_id","token":"<43-char base64url>","host_id","pc_name","sunshine":{"http_port","https_port",...},"moonlight_pin":"1234"}`.
     The connection is now an authenticated session, and the welcome and the backlog follow on it (section 4). The bridge hands
     `moonlight_pin` to the bundled Sunshine as soon as the Thor's Moonlight pairing request is waiting there.
   - wrong: `{"t":"pair_error","error":"wrong_code"|"code_replaced"|"locked","attempts_left":n}`. The connection stays. The Thor
     closes it and starts over with the next code.
5. Thor runs **Moonlight's pairing handshake** with Sunshine (`/pair` on the http port) with **PIN = `moonlight_pin`** (4 digits).
   While it runs, the Thor keeps reading the session, so the backlog never backs up.
6. Bridge → `{"t":"pair_stream","ok":true}` (or `"ok":false,"error":"..."`) once Sunshine took the PIN.
7. If Moonlight's handshake failed, the Thor sends `{"t":"unpair"}`. Desktop drops the device again (`unpaired`), and the Thor says
   why. If Moonlight paired but `pair_stream` never came (15 s), the Thor keeps the pairing, because Moonlight's own PAIRED is the
   proof.
8. The Thor remembers: address, Sunshine's ports and certificate (from the handshake), the bridge port, `token`, `host_id`, `pc_name`.

### 3a. Other network: the PC's address as a second code (Desktop 0.2.37; the user's picks 2026-11-18, design B "Two steps")

Everyone types the 6-digit secret exactly as before. Some Thors cannot see the `_dsforever` advert:

- another subnet;
- a guest or mesh Wi-Fi that drops multicast;
- Tailscale or WireGuard.

Those Thors also type the **network code**. Desktop shows that code under the secret, quieter,
as "Other network": a globe, then smaller boxes. The Thor's pairing panel has the same words
and the same globe:

- An "Other network" button sits beside the keypad. Touch it, or reach it with the controller:
  D-pad down past the boxes, then A.
- Pair with no PC found opens the row by itself, the cursor in it, with "PC not found" under it.

Both sides draw the codes as boxes, in groups of 3.

    net   = entry+ check                                        (digits only; always whole groups of 3)
    entry = 1 + 5 digits: 192.168.0.0/16 (the offset in the range) | 2 + 8: 10.0.0.0/8 | 3 + 7: 172.16.0.0/12
          | 4 + 7: 100.64.0.0/10 (Tailscale) | 5 + 10: any IPv4 | 6 + 5: the bridge port when it is not 48210 (at most once, first)
          | 7 + 5 + 7: 192.168.0.0/16 then 100.64.0.0/10 (home, then Tailscale: the common pair)
          | 0, 8, 9: reserved (the Thor refuses the code)
    check = 1 to 3 digits bringing the code to whole groups of 3; the last is always Damm's check digit over everything before it:
            1 = Damm | 2 = Damm of the entries read backwards, then Damm | 3 = ISO 7064 MOD 97-10's two, then Damm
            none for a lone "1" entry: the commonest code stays 6 digits

The entries are 6 digits or more, and the check is 3 digits at most. The code's length
therefore says where the entries stop. Desktop carries at most two addresses:

1. The home network's IPv4 on the interface with a default gateway. A Hyper-V or WSL switch
   is not used.
2. The first Tailscale IPv4.

Examples:

- LAN 192.168.1.23 = `100 279` (6 digits, no check).
- With Tailscale 100.71.133.93 too = `700 279 049 289 390` (15 digits).

Vectors: `PairAddressTests.cs` (Desktop) and `PairCodeTest.kt` (Thor).

**Typos.** Wherever there is a check, Damm over the whole code catches every single wrong
digit and every swap of neighbours. It also catches a wrong kind digit that moves where the
entries end. The 6-digit home code has two groups and no separate check digit; the user
chose that. It catches only a wrong kind digit or an offset past 65535. Another home address
simply does not answer as this PC (see below).

The Thor joins the two parts (secret + network digits) as one code internally. The Thor
then pairs in this order:

1. A code with an address pairs with the PC that mDNS found at one of its addresses.
2. Else the Thor asks `GET /v1/info` at each address, at once, with a 2.5 s limit. It pairs
   with the first Desktop answer exactly as with an advert. That Desktop's `fp` must then
   match the wss certificate.
3. Else it pairs with the PC picked on the screen.
4. Else it says "PC not reachable at <addresses>".

A typo is refused before anything is dialled: "Check the Other network code." A wrong secret
clears the six boxes and keeps the network digits.

**Trust is unchanged.** The address is only where to dial, as an mDNS answer is. Neither is
authenticated. The proof is keyed by the 6 secret digits alone (step 3). The code's strength
and the bridge's attempt limits are therefore what they were. The network digits are public
facts about the PC and add nothing to guess.

A program at a wrong or spoofed address is in the place a spoofed advert is today, with the
same checks:

- Its certificate must be the one its `/v1/info` names.
- Another Desktop there answers `wrong_code`.

What it can get is the Thor's HMAC over its own nonce. As today, a 6-digit secret cannot
protect that from an offline search. This is why the code is single-use, lives 10 minutes,
and shows each new device in Desktop's list. A PAKE would close it.

Over Tailscale the address is better than an advert: Tailscale itself binds 100.x to the
PC's node key. After pairing, every route is pinned (the bridge's certificate, Sunshine's
certificate). A later impostor at that address then fails the pin.

**Compatibility.** An older Thor app types the 6 digits and pairs by mDNS as before; it has
no Other network row. A new Thor with an older Desktop gets a 6-digit code and pairs as
before. The Thor remembers the address it paired at (`Route.after`). The welcome's `lan` /
`tailscale` lists fill in the other routes, so reconnects need no mDNS. `AddressPolicy` still
moves to the home LAN when mDNS sees the PC there.

## 4. A session (every connection after pairing)

1. Thor → `{"t":"hello","proto":1,"device_id":"<id>","token":"<token>"}` (the first frame).
2. Bridge →
   - good: `{"t":"welcome", ...info (host_id, pc_name, sunshine{}, wow{found, flavor, running}, stream, pairing_open)..., "device_id", "backlog":n}`,
     then the backlog's `doc`s, then `{"t":"backlog_end","count":n}`, then live messages.
   - unknown device or token: `{"t":"error","error":"unauthorized","detail":"..."}`, close **4401**. The Thor stops retrying and
     asks to pair again.
3. On every welcome the Thor drops any half-assembled state and sends `{"t":"focus"}` (bring WoW to the front).
4. *(issue #414)* The welcome (and `/v1/info`) carries `"gt_now"`: the PC's clock when it was sent, on the documents' `gt` scale
   (local time, like WoW's log). The Thor shifts every `gt` of the connection by (its own clock - `gt_now`), so a PC in another time
   zone (or with a drifted clock) still gives "current" documents.

   Without `gt_now` (an older Desktop), the Thor shifts nothing by that value. It instead
   takes the gap of the documents after `backlog_end`, rounded to whole quarter hours (within
   2 min), once that gap has held (within 20 s) for 5 s of the Thor's clock. Otherwise it shifts
   nothing. An older Desktop can send its old log's documents after `backlog_end`, because it
   read them after the bridge was up, and those never hold still.

## 5. The add-on's documents

- `{"t":"doc","seq":<n>,"gt":<ms>,"doc":"<the JSON document as text>"}`. One document that the
  bridge reassembled from the PC's General.log. The bridge ports the Thor's LogTail rules:
  WCB1 magic, `seq|i/n|` parts, `pad|` dropped, CRLF stripped. `gt` is the game's own clock
  from the line's timestamp prefix, on LogTail's day-of-year scale (-1 = unreadable). The Thor
  puts it in the document as `_gt`, exactly as the local reader does.
- `{"t":"gap","seq":n,"expected":m}`. The add-on refused a line. The Thor's status line says
  "gap at seq n (expected m)".
- `{"t":"log","event":"restart"|"switch","path","flavor"}`. WoW restarted, which empties
  General.log at launch, or another WoW log is followed. The backlog is emptied. The Thor says
  "client restarted, resyncing".
- *(Thor extra)* `{"t":"lines","l":["<raw General.log line>", ...]}`. Raw WCB1 lines are
  understood too, with the same reassembly as the local log. A bridge can send lines this way
  if it ever prefers that.

## 6. Status (bridge → Thor)

- `{"t":"status","text":"..."}`. A line for the companion's status bar.
- `{"t":"stream","state":"started"|"stopped"|"unknown"}`. Sunshine's own state.
- `{"t":"focus_result","ok":bool,"why":"..."}`. The answer to `focus`.
- `{"t":"wow","state":"starting"|"running"|"stopped"|"start_failed","why":"..."}`. Desktop
  starting WoW on the PC (S3, feat/stream-desktop f1c653d6). The same state is in
  `welcome.wow.state` / `.why`, and in `focus_result.state` while WoW starts. The Thor shows
  "Starting WoW on your PC…" over the stream, and while connecting, until `running`. It shows
  "WoW didn't start: <why>" for a failure.
- *(issues #304 / #357)* `wow.input` (welcome, `/v1/info`, the `wow` message, `focus_result`)
  says why the Thor's taps cannot reach WoW:
  - `elevated`: WoW runs above Desktop's integrity level (as administrator). Windows then
    drops Sunshine's mouse and keys on it (UIPI). The virtual pad still works.
  - `not_filling`: WoW's client area does not fill the streamed monitor. The companion's taps
    are shares of the whole stream and therefore miss.
  - `""`: fine, or not known.

  `wow.input_why` is the Thor's line for it. A new word holds 4 s before it is said. On a
  change, and right after the welcome while one is set, a `status` carries the line. It says
  "taps reach WoW again" when it clears. Desktop's window shows the same as a notice. The read
  is read-only on the PC: the window's client rectangle and the token's level.

## 7. Control (Thor → bridge)

- `{"t":"focus"}`. Bring the WoW window to the foreground; Sunshine streams the real desktop.
- `{"t":"ping","id":"..."}` → `{"t":"pong","id":"..."}`. Optional; WebSocket pings do the
  keep-alive.
- `{"t":"unpair"}` → `{"t":"unpaired"}`, then close. The device is removed from Desktop.
- `{"t":"addons_status"}` / `{"t":"addons_install"}` → `{"t":"addons",...}`. Desktop's
  add-on install; the Thor does not use it yet.
- **Settings follow** *(Desktop 0.2.37; the user's pick 2026-11-18; build 1489 ruling: ours
  only, WoW's own sync CVars are left to the game. They are on by default on both installs.)*
  DS Forever's OWN two saved tables (WowCompanionDB, WowCompanionSpellsDB) move between the
  Thor's kept copy (SvKeep) and the PC. This happens only down a pinned wss connection, and
  only while WoW is not running on the PC. Merging is the Thor's alone (SvSync / SvMerge):
  - Per entry, the Thor's local entries win the first sync and every conflict.
  - Nothing is ever dropped. The user's hard rule is "dont delete my current hunters settings
    on local".

  Desktop only reads and writes the two files (WowSvSync).
  - Thor → `{"t":"sv_read","v":1,"acct":"<sha-256 hex of the Thor's account folder name, lower-cased; never the name>"}`
    after a welcome with WoW not running. Desktop picks the account folder (the hash's, else the remembered game account's "!" pick
    from login_file, else the only one; else none) and answers
    `{"t":"sv_files","state":"ok"|"none"|"running","why","acct","files":[{"var","exists","text","hash":"<sha-256 of the file>","at"}]}`.
  - Thor → `{"t":"sv_write","v":1,"acct","docs":[{"var","n","lua":"{...}","if_hash"}]}`. The Thor sends it after every `ok`;
    `docs` may be empty. Desktop writes `
<var> = <lua>
` only under these conditions:
    - The file's hash is still `if_hash` ("" = still missing).
    - `n` is greater than 0.
    - The text is a bare table.

    Desktop makes a dated backup first (SavedVariables/dsf-sync-backups, the newest 5), then
    a temp file and a replace. It answers
    `{"t":"sv_written","results":[{"var","state":"written"|"same"|"changed"|"refused"|"running"|"none"|"failed"}]}`.
    `written` / `same` means the PC holds the table. That table is the Thor's base for its
    later three-way merges of the PC's live `svkeep` documents.
  - A start waits up to 6 s for a `sv_write` still owed.
- `pad_click` / `pad_click_result` and `ps_read` / `ps_files` / `ps_write` / `ps_written`
  *(Desktop 0.2.42, welcome `caps`)*. Desktop clicks the pad's cells while streaming, and
  Polestar's own saved tables follow. Section 7 of
  desktop/docs/STREAM_BRIDGE_PROTOCOL.md describes them.

## 8. What the Thor tells the player

| The Thor sees | It says |
|---|---|
| No Wi-Fi | "The Thor isn't on Wi-Fi." |
| The remembered PC's /24 is not this network's, nothing answers, and no mDNS | "The PC is on another network." |
| The PC's address refuses Sunshine's and the bridge's ports | "DS Forever Desktop isn't running." |
| Nothing answers (time-outs) and no mDNS | "The PC isn't answering: it is off or asleep, or Desktop isn't running." |
| Sunshine answers, the bridge does not | "The stream works, but Desktop's bridge isn't answering." |
| Sunshine not paired, or https refuses our certificate; bridge 4401 / `unpaired` | "Pair again: enter the code shown in DS Forever Desktop." |

Every message except "Pair again" retries by itself: 1, 2, 4, 8, then every 15 s, ten tries.
It also retries at once when the network changes.

## 9. Open points

- **No TLS in v1.** The token crosses the home LAN in clear. The code does not: it uses HMAC.
  The Thor already speaks pinned `wss://`. When Desktop can serve TLS, it advertises `tls=1` +
  `fp`, and the Thor uses it with no other change.
- **Sunshine app to stream.** The Thor launches one app from Sunshine's applist, in this order:
  1. "WoW Forever" (Desktop v1's `app_name`);
  2. "DS Forever";
  3. "World of Warcraft";
  4. "Desktop";
  5. the first app in the list.

  S3: tell S2 if the name changes.
- `sid` in the TXT would let the Thor tie the adverts together by Sunshine's uniqueid. It is
  optional; the address works today.
