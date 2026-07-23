
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
  How this system is structured:
 
  - Observation & Violation: simple objects to hold raw camera data and fine details.
  - Fine: keeps a list of all violations for each car and prints the final receipt.
  - Rule interface: allows adding new speed or traffic rules without touching the Radar code.
  - SeatbeltRule / PrivateSpeedRule / TruckSpeedRule: individual checks for each rule.
  - Radar: runs all active rules against incoming cars, saves issued fines,  counts rule hits.
 */

enum VehicleType {
    PRIVATE, TRUCK, BUS
}

class Observation {
    String plateNumber;
    String date;
    VehicleType type;
    double speed;
    boolean seatbelt;

public Observation(String plateNumber, String date, VehicleType type, double speed, boolean seatbelt) {
    this.plateNumber = plateNumber;
        this.date = date;
    this.type = type;
        this.speed = speed;
        this.seatbelt = seatbelt;
    }
}

class Violation {
    String info;
    int amount;

    public Violation(String info, int amount) {
        this.info = info;
        this.amount = amount;
    }
}

class Fine {
    String plate;
    List<Violation> list = new ArrayList<>();

    public Fine(String plate) {
        this.plate = plate;
    }

    public int getTotal() {
        int sum = 0;
        for (Violation v : list) {
            sum += v.amount;
        }
        return sum;
    }

    public void print() {
        System.out.println("Traffic fine for car " + plate);
System.out.println("Total amount:" + getTotal() + " EGP");
        System.out.println("Violations:");
        for (Violation v : list) {
        System.out.println("-" + v.info + " :" + v.amount + " EGP");
        }
        System.out.println();
    }
}

interface Rule {
    Violation check(Observation obs);
}

class SeatbeltRule implements Rule {
  public Violation check(Observation obs) {
        if (!obs.seatbelt) {
            return new Violation("seatbelt not fastened", 100);
        }
        return null;
    }
}

class PrivateSpeedRule implements Rule {
public Violation check(Observation obs) {
        if (obs.type == VehicleType.PRIVATE && obs.speed > 80) {
            return new Violation("speed of " + (int)obs.speed + " exceed max allowed 80", 300);
        }
        return null;
    }
}

class TruckSpeedRule implements Rule {
    public Violation check(Observation obs) {
   if (obs.type == VehicleType.TRUCK && obs.speed > 60) {
  return new Violation("speed of " + (int)obs.speed + " exceed max allowed 60", 300);
        }
        return null;
    }
}

class Radar {
    List<Rule> ruleList = new ArrayList<>();
    List<Fine> fines = new ArrayList<>();
    Map<String, Integer> counts = new HashMap<>();

    public void addRule(Rule r) {
        ruleList.add(r);
    }

    public Fine scan(Observation obs) {
        Fine fine = new Fine(obs.plateNumber);

        for (Rule r : ruleList) {
            Violation v = r.check(obs);
            if (v != null) {
                fine.list.add(v);
                
        String name = r.getClass().getSimpleName();
                counts.put(name, counts.getOrDefault(name, 0) + 1);
            }
        }

        if (fine.list.size() > 0) {
            fines.add(fine);
            return fine;
        }
        return null;
    }
    public void printAllFines() {
        for (Fine f : fines) {
            System.out.println(f.plate + " total: " + f.getTotal() + " EGP");
        }
    }
    public void printStats() {
        for (String k : counts.keySet()) {
            System.out.println(k + ": " + counts.get(k));
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Radar radar = new Radar();
        radar.addRule(new SeatbeltRule());
        radar.addRule(new PrivateSpeedRule());
        radar.addRule(new TruckSpeedRule());
        Observation o1 = new Observation("ABC1234", "2026-03-30", VehicleType.PRIVATE, 94, false);
        Fine f1 = radar.scan(o1);
        if (f1 != null) f1.print();

        Observation o2 = new Observation("TRK9999", "2026-03-30", VehicleType.TRUCK, 75, true);
        Fine f2 = radar.scan(o2);
        if (f2 != null) f2.print();
        radar.printAllFines()
        radar.printStats();
    }
}