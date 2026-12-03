package com.fabienli.dokuwiki.usecase;

import android.os.AsyncTask;

import com.fabienli.dokuwiki.db.AppDatabase;
import com.fabienli.dokuwiki.db.Page;
import com.fabienli.dokuwiki.db.SyncAction;
import com.fabienli.dokuwiki.usecase.callback.PageHtmlRetrieveCallback;

public class ActionListRetrieve extends PoolAsyncTask {
    protected AppDatabase _db;
    PageHtmlRetrieveCallback _pageHtmlRetrieveCallback = null;
    String _pageContent = "";

    private static final String[][] LEVELS = {
            {SyncAction.LEVEL_UPLOAD_FILES, "Upload pages edited in the app"},
            {SyncAction.LEVEL_UPLOAD_MEDIAS, "Upload or delete media changed in the app"},
            {SyncAction.LEVEL_GET_FILES, "Download new or updated pages"},
            {SyncAction.LEVEL_GET_MEDIAS, "Download media files"},
            {SyncAction.LEVEL_GET_DYNAMICS, "Refresh pages with dynamic content (~~NOCACHE~~, indexmenu, catlist)"},
    };

    public ActionListRetrieve(AppDatabase db) {
        _db = db;
    }

    public String getSyncActionList() {
        String itemsList = "<ul>";
        int[] counter = {0,0,0,0,0,0};
        int priority = 0;
        for (SyncAction sa : _db.syncActionDao().getAll()) {
            itemsList += "\n<li>" + sa.toText() + "</li>";
            priority = Integer.parseInt(sa.priority);
            counter[priority]++;
        }
        itemsList += "\n</ul>";
        String htmlPage = "<p>Pending actions are run by priority, lowest first.</p>"+
                "\n<table class=\"inline\">"+
                "\n<tr><th>Prio</th><th>Action</th><th>Pending</th></tr>";
        for (String[] level : LEVELS) {
            htmlPage += "\n<tr><td>" + level[0] + "</td><td>" + level[1] + "</td><td>" + counter[Integer.parseInt(level[0])] + "</td></tr>";
        }
        htmlPage += "\n</table>\n" + itemsList;
        return htmlPage;
    }

    public void getSyncActionListAsync(PageHtmlRetrieveCallback pageHtmlRetrieveCallback) {
        _pageHtmlRetrieveCallback = pageHtmlRetrieveCallback;
        executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }


    @Override
    protected String doInBackground(String... params) {
        _pageContent = getSyncActionList();
        return "ok";
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if(_pageHtmlRetrieveCallback!=null)
            _pageHtmlRetrieveCallback.pageRetrieved(_pageContent);
    }
}
