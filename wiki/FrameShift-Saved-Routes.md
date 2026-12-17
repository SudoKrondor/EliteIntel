# FrameShift Command: Saved Routes

Plot a fleet carrier or neutron route on [Spansh](https://spansh.co.uk), import it into
[FrameShift Command](FrameShift-Command)'s **Route Planner**, and it keeps it. FrameShift Command keeps up to 20
routes, until you delete them. Pick one by voice, and Elite Intel flies it the way it flies its own routes, while
FrameShift Command tracks your progress.

---

## Import the route

1. Plot the route on Spansh: **Fleet Carrier** or **Neutron Plotter**.
2. Download it as **JSON**. A CSV file lacks the system addresses and coordinates Elite Intel needs to fly it, and
   FrameShift Command warns you when you import one.
3. In FrameShift Command, open the **Route Planner** and import the file.

![FrameShift Command Route Planner](images/fsc-route-planner.png)

---

## Pick and fly it

| Say | What happens |
|---|---|
| *"List FrameShift routes"*, *"show my saved routes"* | Your saved routes on the overlay, numbered, each marked CARRIER or NEUTRON, in the order the Route Planner lists them. |
| *"Use FrameShift route 3"*, *"fly route 3"* | Loads route 3 and starts flying it. |
| *"Next page"*, *"previous page"* | Turns the card. |
| *"Close the routes list"* | Puts the card away. The numbers still work. |

![FrameShift routes on the overlay](images/ei-overlay-fsc-routes.png)

Loading a route replaces the carrier route or the neutron route Elite Intel had plotted before. FrameShift Command
starts tracking it too, as if you had pressed its **Track** button, and VEGA says so. If FrameShift Command will not
track it (the route was planned for another ship or another carrier), VEGA tells you why, and flies it anyway.

Galaxy Plotter routes are not offered: Elite Intel cannot put such a route into the game.

### A carrier route

For your own fleet carrier. Squadron carriers are not offered.

- **Your carrier is on the route:** VEGA starts from where it is.
- **Your carrier is somewhere else:** she plots the approach from the carrier to the start of the route on Spansh,
  using your carrier's tritium and load, and the route follows on from it. If the start is more than 2,000 light
  years from the carrier, she tells you how far it is and plots nothing.
- **Your carrier is already at the end:** there is nothing to fly.

VEGA says the destination, the number of jumps and the tritium. Then fly it as usual:
*"enter the next carrier destination"* in the carrier's galaxy map. See [Navigation](Navigation-Assistance).

### A neutron route

- **You are on the route:** VEGA starts from where you are.
- **You are somewhere else:** the first plot takes you to the start of the route.

VEGA says the destination and the number of waypoints. Then fly it as usual:
*"plot the route to the next neutron star"*.

---

## When it does not work

| You hear | What to do |
|---|---|
| There are no saved carrier or neutron routes | Import one into FrameShift Command's Route Planner. |
| This route has no system addresses | It was imported from a CSV file. Download it from Spansh as JSON and import it again. |
| That route is no longer saved | It was deleted in FrameShift Command. Ask for the list again. |
| We are already at the end of that route | There is nothing left to fly. |
| FrameShift is following a different commander | Load the same commander in both apps. |
| FrameShift did not answer, or is not connected | See [With Elite Intel](FrameShift-Elite-Intel#when-it-does-not-work). |
