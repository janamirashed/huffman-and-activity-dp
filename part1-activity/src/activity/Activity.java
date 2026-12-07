package activity;

// holds start time, finish time, and weight for one activity
public class Activity implements Comparable<Activity> {
    private final int start;
    private final int finish;
    private final long weight;

    public Activity(int start, int finish, long weight) {
        this.start = start;
        this.finish = finish;
        this.weight = weight;
    }

    public int getStart() {
        return start;
    }

    public int getFinish() {
        return finish;
    }

    public long getWeight() {
        return weight;
    }

    @Override
    public int compareTo(Activity other) {
        return Integer.compare(this.finish, other.finish);
    }
}
