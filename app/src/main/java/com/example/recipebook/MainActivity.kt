package com.example.recipebook


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper

class MainActivity : AppCompatActivity() {

    private lateinit var etRecipeTitle: EditText
    private lateinit var etRecipeDescription: EditText
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etRecipeTitle = findViewById(R.id.etRecipeTitle)
        etRecipeDescription =
            findViewById(R.id.etRecipeDescription)

        val btnAddSweet: Button =
            findViewById(R.id.btnAddSweet)

        val btnAddSavory: Button =
            findViewById(R.id.btnAddSavory)

        val recyclerView: RecyclerView =
            findViewById(R.id.rvRecipes)

        recipeAdapter = RecipeAdapter { recipe ->
            showRecipeDialog(recipe)
        }

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = recipeAdapter

        btnAddSweet.setOnClickListener {
            addRecipe(Flavor.SWEET)
        }

        btnAddSavory.setOnClickListener {
            addRecipe(Flavor.SAVORY)
        }

        setupSwipeToDelete(recyclerView)

        // Sample recipes
        recipeAdapter.addRecipe(
            Recipe(
                "Chocolate Cake",
                "A soft and moist chocolate cake made with cocoa powder, flour, eggs, and sugar.",
                Flavor.SWEET
            )
        )

        recipeAdapter.addRecipe(
            Recipe(
                "Pancakes",
                "Fluffy pancakes served with butter and syrup.",
                Flavor.SWEET
            )
        )

        recipeAdapter.addRecipe(
            Recipe(
                "Chicken Adobo",
                "Chicken cooked with soy sauce, vinegar, garlic, and spices.",
                Flavor.SAVORY
            )
        )

        recipeAdapter.addRecipe(
            Recipe(
                "Fried Rice",
                "Rice stir-fried with garlic, egg, and vegetables.",
                Flavor.SAVORY
            )
        )
    }

    private fun addRecipe(flavor: Flavor) {

        val title = etRecipeTitle.text.toString().trim()
        val description =
            etRecipeDescription.text.toString().trim()

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(
                this,
                "Please enter the title and description!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val recipe = Recipe(
            title,
            description,
            flavor
        )

        recipeAdapter.addRecipe(recipe)

        etRecipeTitle.text.clear()
        etRecipeDescription.text.clear()

        Toast.makeText(
            this,
            "Recipe added successfully!",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showRecipeDialog(recipe: Recipe) {

        AlertDialog.Builder(this)
            .setTitle(recipe.title)
            .setMessage(recipe.description)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun setupSwipeToDelete(
        recyclerView: RecyclerView
    ) {

        val swipeCallback = object :
            ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
            ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun getSwipeDirs(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                return if (
                    recipeAdapter.isRecipe(viewHolder.adapterPosition)
                ) {
                    super.getSwipeDirs(recyclerView, viewHolder)
                } else {
                    0
                }
            }

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.adapterPosition

                recipeAdapter.removeRecipe(position)

                Toast.makeText(
                    this@MainActivity,
                    "Recipe deleted!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        ItemTouchHelper(swipeCallback)
            .attachToRecyclerView(recyclerView)
    }
}