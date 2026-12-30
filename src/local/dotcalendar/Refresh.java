package local.dotcalendar;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.provider.CalendarContract;

/** Redraws the widgets when the calendar changes. A content trigger fires once, so it re-arms itself. */
public class Refresh extends JobService {
    static void schedule(Context c) {
        c.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(1, new ComponentName(c, Refresh.class))
                .addTriggerContentUri(new JobInfo.TriggerContentUri(CalendarContract.CONTENT_URI,
                        JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS))
                .setTriggerContentUpdateDelay(1000).setTriggerContentMaxDelay(5000).build());
    }

    @Override
    public boolean onStartJob(JobParameters p) {
        Widget.updateAll(this);
        schedule(this);
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters p) {
        return true;
    }
}
