package com.seg2505.uTaste.fragments.waiter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.fragments.chef.RecipeViewModel;

/**
 * A fragment representing a list of Items.
 */
public class WaiterRecipesFragment extends Fragment {

    // TODO: Customize parameter argument names
    private static final String ARG_COLUMN_COUNT = "column-count";
    // TODO: Customize parameters
    private int mColumnCount = 1;

    private RecipeViewModel vm;
    private MyWaiterRecipeRecyclerViewAdapter adapter;

    /**
     * Mandatory empty constructor for the fragment manager to instantiate the
     * fragment (e.g. upon screen orientation changes).
     */
    public WaiterRecipesFragment() {
    }

    // TODO: Customize parameter initialization
    @SuppressWarnings("unused")
    public static WaiterRecipesFragment newInstance(int columnCount) {
        WaiterRecipesFragment fragment = new WaiterRecipesFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_COLUMN_COUNT, columnCount);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            mColumnCount = getArguments().getInt(ARG_COLUMN_COUNT);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_waiter_recipes_list, container, false);
        vm = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);
        adapter = new MyWaiterRecipeRecyclerViewAdapter();

        // Set click listener to open recipe details
        adapter.setOnRecipeClickListener(recipe -> {
            Bundle bundle = new Bundle();
            bundle.putInt("recipeId", recipe.getId());
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_waiterRecipesFragment_to_waiterRecipeDetailsFragment, bundle);
        });

        RecyclerView recyclerView = (RecyclerView) view;
        recyclerView.setLayoutManager(new GridLayoutManager(view.getContext(), 1));
        recyclerView.setAdapter(adapter);

        vm.getAllRecipes().observe(getViewLifecycleOwner(), adapter::submitList);

        return view;
    }
}
