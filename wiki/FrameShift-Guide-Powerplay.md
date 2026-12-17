# FrameShift Command: Powerplay

The **Powerplay** page follows your pledge, rank and merits from the game journal, finds systems to work in, and keeps
the ones you choose as targets with your own priority and notes. An optional **Intelligence** tab adds community
reports from EliteHub.

The page has five tabs: **My Power**, **Intelligence**, **Systems**, **Targets** and **Strategy**. All of them except
**Intelligence** work offline, from your own journal. FrameShift Command never pledges, defects or leaves a power for
you.

---

## My Power

- **Pledged power**: your power, your **Recorded loyalty rank** and **Recorded merits**, each with the time the
  journal last reported it. The rank bar towards the next rank is a reference figure: the game's rank is what counts.
- **Power information** opens your power's details and its rewards, with a link to find the signature module in
  Outfitting.
- The figures below show the merits you earned under this pledge and this session, and when the next weekly tick is
  due (UTC).
- **Merit activity** lists your latest merits. **View all / filter** opens the full history, which you can filter
  by system, activity, power and dates.
- **Current system** shows who controls the system you are in, and its state.

---

## Systems

**Systems** searches the systems FrameShift Command has seen in your journal. It only knows systems you have visited,
so it grows as you fly.

1. Set the **Reference system**, or click the button beside it to use your current system.
2. Choose a **Search radius** (100 to 5,000 LY), the **Controlling power**, the **State** and the **Evidence
   freshness** (how old a record may be). Set the **Sort** order.
3. Click **Search systems**.
4. Click a system in the results. The panel beside them shows its controlling power, the powers in range, its state,
   its controlling faction and population, and the control progress last recorded.

**Open System Search**, **Open Mining** and **Open Commodities** take that system to those pages.

---

## Targets

**Targets** searches the same way, for systems your power can act on, and keeps the ones you save.

### Save a target

1. Open **Targets**. Set the **Reference system** and **Search radius**, the **Selected power** and **State**.
2. Choose the **Target type**: **Acquisition**, **Reinforcement**, **Undermining** or **Defence**.
3. Click **Search targets**, then click a system in the results.
4. In **Target details**, click **Save as target**. The target is saved with the target type you searched for.
5. Set **My priority** to **High**, **Normal** or **Low**, and write what you plan to do there in **My target notes**
   (up to 500 characters).
6. Click **Save notes**. The page says **Notes saved locally.**

To see every target you saved, set **Target type** to **Saved** and search. Saved targets are kept wherever they
are, so the radius does not apply. Select one to change its priority or notes, or click **Remove target**.

![Powerplay Targets tab with a saved target](images/fsc-guide-powerplay-targets.png)

---

## Strategy

**Strategy** draws your power's support network around a system you pick, from the systems in your journal:
strongholds and fortified systems support the systems within their range. Zoom in and out, or click **Reset view**.

Under **Strategic assessment**, choose a **Modelled scenario**: **Remove selected anchor**, **Change selected anchor
to Fortified** or **Change selected anchor to Exploited**. **Potential impact** lists the systems that would lose all
the support FrameShift Command knows of.

These are "what if" scenarios on the systems you have seen, not forecasts. A system you have not visited can still
be supporting the others.

---

## Intelligence (EliteHub)

The **Intelligence** tab searches community reports from EliteHub, so you can see systems you have never visited.
It is off until you agree to it:

1. Open **Intelligence** and expand **Powerplay Intelligence settings** (the same settings are in **Settings →
   Providers & Privacy → Powerplay Intelligence**).
2. Switch on **Enable EliteHub community data**.
3. Optional: paste an EliteHub key into **Optional EliteHub API key** and click **Store EliteHub key securely**. It
   goes into your system's credential store. Searching works without a key.

Then set the **Reference system** (or **Use current system**), the power, the reported state and the radius, and
click **Search community systems**. Click a report to see its details, including **Reported acquisition conflicts**.
**Current system · community observation** compares what your journal says with what the community reports.

FrameShift Command sends EliteHub only the system names, power and state you search for. It never sends your journal
or your commander name. Results are kept for ten minutes; **Refresh reports** asks again. Community reports can be
out of date, and territory changes at every weekly tick.

**Enable Powerplay Intelligence**, on by default, must stay on for the Intelligence tab to search, and for
Powerplay notices, such as a change of control seen in your current system.

---

## With Elite Intel

While you are pledged, Elite Intel lists every target you saved here, highest priority first, whatever the page's
filters show, and plots the route to the one you pick. See
[Powerplay targets](FrameShift-Saved-Places#powerplay-targets).
