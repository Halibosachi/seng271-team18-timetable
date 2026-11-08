import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Instructor;
import model.Room;
import model.SpecialRequest;

public class DataLoader {
    private List<String> warnings;

    public DataLoader() {
        this.warnings = new ArrayList<>();
    }

    public void loadInputData() {
        System.out.println("Loading input files (skeleton for Code v1)...");
    }

    public List<Course> loadCourses(String path) {
        return new ArrayList<>();
    }

    public List<Instructor> loadInstructors(String path) {
        return new ArrayList<>();
    }

    public List<Room> loadRooms(String path) {
        return new ArrayList<>();
    }

    public List<SpecialRequest> loadRequests(String path) {
        return new ArrayList<>();
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
