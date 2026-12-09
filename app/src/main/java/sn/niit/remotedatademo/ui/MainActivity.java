package sn.niit.remotedatademo.ui;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import sn.niit.remotedatademo.R;
import sn.niit.remotedatademo.model.DataSourceType;

/**
 * Vue principale (architecture MVVM).
 *
 * <p>Ne contient aucune logique réseau ni SQL : elle observe simplement le {@link ProductViewModel}
 * sur le Main Thread, affiche la vue correspondant à l'état {@link UiStatus} courant
 * et met à jour le bandeau visuel de provenance (Bleu = Remote API, Vert = Cache Local Room).</p>
 */
public class MainActivity extends AppCompatActivity {

    private TextView txtSourceBanner;
    private LinearLayout layoutLoading;
    private RecyclerView recyclerProducts;
    private LinearLayout layoutEmpty;
    private LinearLayout layoutError;
    private TextView txtErrorMessage;

    private ProductAdapter adapter;
    private ProductViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Liaison des vues XML et configuration du RecyclerView
        txtSourceBanner = findViewById(R.id.txtSourceBanner);
        layoutLoading = findViewById(R.id.layoutLoading);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        layoutError = findViewById(R.id.layoutError);
        txtErrorMessage = findViewById(R.id.txtErrorMessage);

        adapter = new ProductAdapter();
        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));
        recyclerProducts.setAdapter(adapter);

        // 2. Récupération du ViewModel (conservé automatiquement lors d'une rotation d'écran)
        viewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        // 3. Observation réactive des 4 états d'interface (exécutée sur le Main Thread)
        viewModel.getUiState().observe(this, state -> {
            if (state == null) return;

            // Masque toutes les zones avant d'afficher uniquement celle qui correspond à l'état courant
            txtSourceBanner.setVisibility(View.GONE);
            layoutLoading.setVisibility(View.GONE);
            recyclerProducts.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.GONE);
            layoutError.setVisibility(View.GONE);

            switch (state.getStatus()) {
                case LOADING:
                    layoutLoading.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    adapter.submitList(state.getData());
                    recyclerProducts.setVisibility(View.VISIBLE);
                    updateSourceBanner(state.getSource());
                    break;

                case EMPTY:
                    layoutEmpty.setVisibility(View.VISIBLE);
                    break;

                case ERROR:
                    txtErrorMessage.setText(state.getErrorMessage());
                    layoutError.setVisibility(View.VISIBLE);
                    break;
            }
        });

        // 4. Actions utilisateur : Actualiser, Réessayer et Vider le cache Room
        findViewById(R.id.btnRefresh).setOnClickListener(v -> viewModel.loadProducts());
        findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.loadProducts());
        findViewById(R.id.btnClearCache).setOnClickListener(v -> viewModel.clearCacheAndReload());
    }

    /**
     * Met à jour le texte et les couleurs du bandeau selon la source réelle des données affichées.
     *
     * @param source {@link DataSourceType#REMOTE} (bleu) ou {@link DataSourceType#LOCAL_CACHE} (vert).
     */
    @SuppressLint("SetTextI18n")
    private void updateSourceBanner(DataSourceType source) {
        txtSourceBanner.setVisibility(View.VISIBLE);
        if (source == DataSourceType.REMOTE) {
            txtSourceBanner.setText("Source : Remote Data (API REST · En ligne)");
            txtSourceBanner.setBackgroundColor(Color.parseColor("#EEF3FC"));
            txtSourceBanner.setTextColor(Color.parseColor("#00338D"));
        } else {
            txtSourceBanner.setText("Source : Local Data (Cache Room · Hors ligne)");
            txtSourceBanner.setBackgroundColor(Color.parseColor("#ECFDF5"));
            txtSourceBanner.setTextColor(Color.parseColor("#0F766E"));
        }
    }
}
