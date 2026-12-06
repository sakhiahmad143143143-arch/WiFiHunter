package com.wifihunter;

import android.net.wifi.ScanResult;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter that renders one Wi-Fi scan result per row.
 *
 * <p>Each row shows the SSID, BSSID, security type, signal level, frequency and
 * channel. The adapter reuses {@link SecurityUtils} so the list and the detail
 * screen always report the same security classification.</p>
 */
public class NetworkAdapter extends RecyclerView.Adapter<NetworkAdapter.NetworkViewHolder> {

    /** Callback invoked when a row is tapped. */
    public interface OnNetworkClickListener {
        void onNetworkClick(ScanResult network);
    }

    private final List<ScanResult> networks;
    private final OnNetworkClickListener listener;

    public NetworkAdapter(List<ScanResult> networks, OnNetworkClickListener listener) {
        this.networks = networks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NetworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.network_item, parent, false);
        return new NetworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NetworkViewHolder holder, int position) {
        ScanResult network = networks.get(position);
        holder.bind(network, listener);
    }

    @Override
    public int getItemCount() {
        return networks.size();
    }

    /** Holds references to the views of a single network row. */
    public static class NetworkViewHolder extends RecyclerView.ViewHolder {

        private final TextView ssidText;
        private final TextView bssidText;
        private final TextView securityText;
        private final TextView signalStrengthText;
        private final TextView frequencyText;
        private final TextView channelText;

        NetworkViewHolder(@NonNull View itemView) {
            super(itemView);
            ssidText = itemView.findViewById(R.id.ssidText);
            bssidText = itemView.findViewById(R.id.bssidText);
            securityText = itemView.findViewById(R.id.securityText);
            signalStrengthText = itemView.findViewById(R.id.signalStrengthText);
            frequencyText = itemView.findViewById(R.id.frequencyText);
            channelText = itemView.findViewById(R.id.channelText);
        }

        void bind(final ScanResult network, final OnNetworkClickListener listener) {
            String ssid = network.SSID == null || network.SSID.isEmpty()
                    ? itemView.getContext().getString(R.string.hidden_network)
                    : network.SSID;

            ssidText.setText(ssid);
            bssidText.setText(network.BSSID);
            securityText.setText(SecurityUtils.getSecurityLabel(network));
            signalStrengthText.setText(SecurityUtils.getSignalDescription(network.level));
            frequencyText.setText(SecurityUtils.getFrequencyLabel(network.frequency));
            channelText.setText(SecurityUtils.getChannelLabel(network.frequency));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNetworkClick(network);
                }
            });
        }
    }
}
