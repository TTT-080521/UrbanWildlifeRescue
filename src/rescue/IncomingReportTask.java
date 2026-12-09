package rescue;

public class IncomingReportTask implements Runnable {

    private int lineNumber;
    private String row;
    private IncidentManager incidentManager;

    private boolean accepted;
    private String result;

    public IncomingReportTask(int lineNumber, String row, IncidentManager incidentManager) {
        this.lineNumber = lineNumber;
        this.row = row;
        this.incidentManager = incidentManager;
    }

    @Override
    public void run() {
        try {
            this.result = incidentManager.importReport(lineNumber, row);
            this.accepted = true;
        } catch (RescueSystemException e) {
            this.result = e.getMessage();
            this.accepted = false;
        }
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getResult() {
        return result;
    }

    public String getRow() {
        return row;
    }
}