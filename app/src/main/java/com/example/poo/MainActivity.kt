package com.example.poo

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    lateinit var joueur: Joueur
    lateinit var labyrinthe: Labyrinthe
    lateinit var pacman: Personnage
    lateinit var fantomes: HashSet<Personnage>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        joueur = Joueur()
        labyrinthe = findViewById(R.id.labyrintheView)
        pacman = Personnage("Pacman", 0, 5)
        labyrinthe.pacman = pacman
        fantomes = HashSet<Personnage>()
        labyrinthe.joueur = joueur

        labyrinthe.fantomes = fantomes
        val nomsFantomes = listOf("fantome1", "fantome2", "fantome3", "fantome4")
        for (i in 0..3) {
            val f = Personnage(nomsFantomes[i], 3+i, 3)
            fantomes.add(f)
        }
        val texte: TextView = findViewById(R.id.monTexte)
        labyrinthe.texteScore = texte

    }

    fun dessine(view: View) {
        val texte : TextView = findViewById(R.id.monTexte)
        texte.setText("Nombre de vie : " + joueur.nbVie + " Score : " + joueur.score)
        Toast.makeText(this, "On joue a Pacman !", Toast.LENGTH_SHORT).show()
        labyrinthe.startGame()

    }

    fun haut(view: View) {
        pacman.deplacer(labyrinthe.grille, labyrinthe.nCol, labyrinthe.nLig, 'H')
    }

    fun bas(view: View) {
        pacman.deplacer(labyrinthe.grille, labyrinthe.nCol, labyrinthe.nLig, 'B')
    }

    fun droite(view: View) {
        pacman.deplacer(labyrinthe.grille, labyrinthe.nCol, labyrinthe.nLig, 'D')
    }

    fun gauche(view: View) {
        pacman.deplacer(labyrinthe.grille, labyrinthe.nCol, labyrinthe.nLig, 'G')
    }
}