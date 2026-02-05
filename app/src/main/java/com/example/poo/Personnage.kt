package com.example.poo

class Personnage {
    var nom: String
    var deplacement: Char
    var x: Int
    var y: Int
    var vitesse: Int

    init {
        deplacement = '0'
        vitesse = 1
    }

    constructor(nom: String, x: Int, y: Int) {
        this.nom = nom
        this.x = x
        this.y = y
    }

    fun estLibre(grille: Array<Array<Char>>, x: Int, y: Int, nCol: Int, nLig: Int): Boolean {
        return x in 0 until nCol &&
                y in 0 until nLig &&
                grille[y][x] != 'M'
    }

    fun deplacer(grille: Array<Array<Char>>, nCol: Int, nLig: Int, direction: Char? = null) {

        var nx = x
        var ny = y

        if (direction == null) {
            // déplacement aléatoire pour fantôme
            when ((0..3).random()) {
                0 -> nx++
                1 -> nx--
                2 -> ny++
                3 -> ny--
            }
        } else {
            // déplacement pour Pacman
            when (direction) {
                'H' -> ny--
                'B' -> ny++
                'G' -> nx--
                'D' -> nx++
            }
        }

        if (estLibre(grille, nx, ny, nCol, nLig)) {
            x = nx
            y = ny
        }
    }

}