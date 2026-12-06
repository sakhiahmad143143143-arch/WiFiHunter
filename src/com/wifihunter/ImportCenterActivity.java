package com.wifihunter;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class ImportCenterActivity extends AppCompatActivity {
    private static final int PICK_FILE = 2001;
    private ScriptManager scriptManager;
    private ListView scriptList;
    private ArrayAdapter<String> adapter;
    private ProgressBar progressBar;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_import_center);

        scriptManager = new ScriptManager(this);
        scriptList = findViewById(R.id.scriptList);
        progressBar = findViewById(R.id.progressBar);
        emptyText = findViewById(R.id.emptyText);
        Button importButton = findViewById(R.id.importButton);
        Button githubButton = findViewById(R.id.githubButton);
        githubButton.setOnClickListener(v -> startActivity(new Intent(this, GitHubImportActivity.class)));

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        scriptList.setAdapter(adapter);
        refreshList();

        importButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            startActivityForResult(intent, PICK_FILE);
        });

        scriptList.setOnItemLongClickListener((parent, view, position, id) -> {
            String name = adapter.getItem(position);
            if (name != null) {
                scriptManager.deleteScript(name);
                refreshList();
                Toast.makeText(this, "Deleted: " + name, Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) importFile(uri);
        }
    }

    private void importFile(Uri uri) {
        progressBar.setVisibility(View.VISIBLE);
        try {
            String name = uri.getLastPathSegment();
            if (name == null || name.isEmpty()) name = "imported_script";
            // sanitize
            name = name.replaceAll("[^a-zA-Z0-9._-]", "_");

            InputStream is = getContentResolver().openInputStream(uri);
            BufferedReader r = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append("\n");
            r.close();

            boolean ok = scriptManager.addScript(name, sb.toString());
            if (ok) {
                Toast.makeText(this, "Imported: " + name, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Import failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            progressBar.setVisibility(View.GONE);
            refreshList();
        }
    }

    private void refreshList() {
        adapter.clear();
        List<String> scripts = scriptManager.listScripts();
        adapter.addAll(scripts);
        emptyText.setVisibility(scripts.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
