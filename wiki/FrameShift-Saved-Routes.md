# FrameShift Command: Saved Routes

Plot a fleet carrier or neutron route on [Spansh](https://spansh.co.uk), import it into
[FrameShift Command](FrameShift-Command)'s **Route Planner**, and it keeps it. FrameShift Command keeps up to 20
routes, until you delete them. Pick one by voice, and Elite Intel flies it the way it flies its own routes, while
FrameShift Command tracks your progress.

---

## Import the route

1. Plot the route on Spansh: **Fleet Carrier** or **Neutron Plotter**.
2. Download it as **JSON**. A CSV file lacks the star coordinates Elite Intel needs to fly it.
3. In FrameShift Command, open the **Route Planner** and import the file.

![FrameShift Command Route Planner](images/fsc-route-planner.png)

---

## Pick and fly it

| Say | What happens |
|---|---|
| *"List FrameShift routes."* | Your saved routes on the overlay, numbered, each marked CARRIER or NEUTRON. |
| *"Use FrameShift route 3."* | Loads route 3 and starts flying it. |
| *"Next routes page"*, *"previous routes page"*, *"close the routes list"* | Works the card. Closed, the numbers still work. |

![FrameShift routes on the overlay](images/ei-overlay-fsc-routes.png)

Loading a route replaces the carrier route or the neutron route Elite Intel had plotted before.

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
| You have no saved routes | Import one into FrameShift Command's Route Planner. |
| The route needs re-importing as JSON | It was imported from a CSV file. Download it from Spansh as JSON and import it again. |
| That route is no longer saved | It was deleted in FrameShift Command. Ask for the list again. |
| FrameShift is following a different commander | Switch FrameShift Command to the commander you are playing. |
| FrameShift did not answer, or is not connected | See [Voice Control](FrameShift-Voice-Control). |
