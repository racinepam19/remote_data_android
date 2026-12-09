package sn.niit.remotedatademo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import sn.niit.remotedatademo.R;
import sn.niit.remotedatademo.model.Product;

/**
 * Adapter RecyclerView affichant les modèles métier Product (indépendant du format JSON ou SQLite).
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> items = new ArrayList<>();

    public void submitList(List<Product> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = items.get(position);
        holder.txtTitle.setText(product.getTitle());
        holder.txtCategory.setText(product.getCategory() != null ? product.getCategory().toUpperCase(Locale.ROOT) : "");
        holder.txtPrice.setText(String.format(Locale.FRANCE, "%.2f $", product.getPrice()));
        holder.txtDescription.setText(product.getDescription());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        final TextView txtTitle;
        final TextView txtCategory;
        final TextView txtPrice;
        final TextView txtDescription;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtDescription = itemView.findViewById(R.id.txtDescription);
        }
    }
}
