# fawry-task
# How this system is structured:
 
   - Observation & Violation: simple objects to hold raw camera data and fine details.
  - Fine: keeps a list of all violations for each car and prints the final receipt.
  - Rule interface: allows adding new speed or traffic rules without touching the Radar code.
   - SeatbeltRule / PrivateSpeedRule / TruckSpeedRule: individual checks for each rule.
  - Radar: runs all active rules against incoming cars, saves issued fines,  counts rule hits.
