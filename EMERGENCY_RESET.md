# Can't sign in to EverTrace?

Work through these in order. Most of the time step 1 or 2 gets you back in
**without losing any data**.

## 1. Forgot your password

1. On the sign-in screen, click **Forgot password?**
2. Type your **recovery code** (the `XXXX-XXXX-XXXX-XXXX` code you saved when you
   first set up the app).
3. Set a new password.

The app shows you a **brand-new recovery code** right after — write this one
down too, because the old one stops working.

## 2. Forgot your username

On the sign-in screen, click **Forgot username?** — the app shows it to you.
(There's only one account, so the username is not secret.)

## 3. Forgot your recovery code (but you still know your password)

1. Sign in as normal.
2. In the left sidebar, click **Recovery code**.
3. Confirm your password — the app shows you a new code. Save it.

## 4. Lost BOTH your password and your recovery code

This is the last resort. It needs the database file directly. **Your inventory,
orders, and photos are kept** — only the sign-in is cleared, and the app will
ask you to create a new owner account the next time it opens.

1. **Close EverTrace completely.**
2. Find the file named **`inventory.db`**. It sits in the same folder the app
   runs from. If you're not sure where that is:
   - **Windows:** open the Start menu, search for `inventory.db`.
   - or open PowerShell and run:
     `Get-ChildItem -Path C:\ -Filter inventory.db -Recurse -ErrorAction SilentlyContinue`
3. Clear just the sign-in, keeping all your data. Use either tool:
   - **DB Browser for SQLite** (free, https://sqlitebrowser.org) — open
     `inventory.db`, go to **Execute SQL**, run:
     `DELETE FROM users;`
     then click **Write Changes**.
   - or, if you have the `sqlite3` command:
     `sqlite3 inventory.db "DELETE FROM users;"`
4. **Reopen EverTrace.** It shows the "create owner account" screen. Set a new
   username and password — and save the new recovery code it gives you.

### Completely fresh start (ERASES everything)

Only if you truly want to wipe the store's data: close the app and **delete the
`inventory.db` file** (and the `images/` folder, if you also want to drop item
photos). The next launch starts empty, as if newly installed. **This cannot be
undone — back up `inventory.db` first if there's any chance you'll want the data.**

---

### A note on how safe this is

The recovery code is never stored in a way anyone can read — only a scrambled
(hashed) version is kept — so even someone who opens `inventory.db` can't read
your code or your password out of it. But the sign-in is a convenience lock, not
a vault: anyone who can open `inventory.db` on this computer can clear it using
step 4. Keep regular backups of `inventory.db` somewhere safe.
