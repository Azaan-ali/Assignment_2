import org.example.customComponents.upload.*;
import javax.swing.*;
import java.awt.*;

public class uploadTask extends JFrame {

    public uploadTask() {
        setTitle("Upload Task");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        

        // Components
        add(new TopPanel("Upload Task"), BorderLayout.NORTH);
    String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
    String tasksDir = base + "//Tasks";
    String targetFile = "tasks.txt";
    if (org.example.dao.Data.project != null) targetFile = org.example.dao.Data.getTasksFilenameForProject(org.example.dao.Data.project.getProjectId());
    add(new CenterPanel(tasksDir, targetFile), BorderLayout.CENTER);
        add(new BottomPanel("Task"), BorderLayout.SOUTH);
    }
}
