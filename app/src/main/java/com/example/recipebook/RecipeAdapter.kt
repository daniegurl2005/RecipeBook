package com.example.recipebook


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

sealed class RecipeListItem {
    data class Header(val flavor: Flavor) : RecipeListItem()
    data class RecipeItem(val recipe: Recipe) : RecipeListItem()
}

class RecipeAdapter(
    private val onRecipeClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val recipes = mutableListOf<Recipe>()

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_RECIPE = 1
    }

    private val items: List<RecipeListItem>
        get() {
            val result = mutableListOf<RecipeListItem>()

            Flavor.values().forEach { flavor ->
                val filtered = recipes.filter { it.flavor == flavor }

                if (filtered.isNotEmpty()) {
                    result.add(RecipeListItem.Header(flavor))

                    filtered.forEach {
                        result.add(RecipeListItem.RecipeItem(it))
                    }
                }
            }

            return result
        }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is RecipeListItem.Header -> TYPE_HEADER
            is RecipeListItem.RecipeItem -> TYPE_RECIPE
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvFlavor)
    }

    class RecipeViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {
        val title: TextView =
            view.findViewById(R.id.tvRecipeTitle)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {

        val inflater = LayoutInflater.from(parent.context)

        return if (viewType == TYPE_HEADER) {
            val view = inflater.inflate(
                R.layout.item_flavor, parent, false
            )
            HeaderViewHolder(view)
        } else {
            val view = inflater.inflate(
                R.layout.item_recipe, parent, false
            )
            RecipeViewHolder(view)
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        when (val item = items[position]) {

            is RecipeListItem.Header -> {
                val header = holder as HeaderViewHolder
                header.title.text =
                    if (item.flavor == Flavor.SWEET)
                        "♡ SWEET RECIPES"
                    else
                        "♡ SAVORY RECIPES"
            }

            is RecipeListItem.RecipeItem -> {
                val recipeHolder = holder as RecipeViewHolder

                recipeHolder.title.text = item.recipe.title

                recipeHolder.itemView.setOnClickListener {
                    onRecipeClick(item.recipe)
                }
            }
        }
    }

    fun addRecipe(recipe: Recipe) {
        recipes.add(recipe)
        notifyDataSetChanged()
    }

    fun removeRecipe(position: Int) {
        val item = items.getOrNull(position)

        if (item is RecipeListItem.RecipeItem) {
            recipes.remove(item.recipe)
            notifyDataSetChanged()
        }
    }

    fun isRecipe(position: Int): Boolean {
        val item = items.getOrNull(position)
        return item is RecipeListItem.RecipeItem
    }
}