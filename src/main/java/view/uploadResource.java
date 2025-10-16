import org.example.customComponents.upload.*;
import javax.swing.*;
import java.awt.*;

public class uploadResource extends JFrame {

    public uploadResource() {
        setTitle("Upload Resource");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        

        // Components
        add(new TopPanel("Upload Resource"), BorderLayout.NORTH);
    String base = "C://Users//ahmad//IdeaProjects//SCD_Assignments//ass2//src//main//resources//uploadedFiles";
    String resDir = base + "//Resources";
    String targetFile = "allocations.txt";
    if (org.example.dao.Data.project != null) targetFile = org.example.dao.Data.getAllocFilenameForProject(org.example.dao.Data.project.getProjectId());
    add(new CenterPanel(resDir, targetFile), BorderLayout.CENTER);
        add(new BottomPanel("Resource"), BorderLayout.SOUTH);
    }
}