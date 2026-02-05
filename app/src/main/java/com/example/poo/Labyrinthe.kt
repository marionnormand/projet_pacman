package com.example.poo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import android.widget.Toast
import kotlin.dec

class Labyrinthe(context: Context, attrs: AttributeSet) : View(context, attrs) {
    var grille: Array<Array<Char>>
    var nCol: Int = 11
    var nLig: Int = 16
    var pacman: Personnage? = null
    var fantomes: HashSet<Personnage>? = null
    var joueur : Joueur? = null
    var pacgommes : Bitmap? = null
    var bFantomes: MutableMap<String, Bitmap> = mutableMapOf()
    var bPacman : Bitmap? = null
    private val p1 = Paint()
    private val p2 = Paint()

    var texteScore: TextView? = null


    init {
        //grille = Array(nLig) { IntArray(nCol) }
        grille = arrayOf(
            arrayOf('M', 'M', 'M', 'M', 'M', 'M', 'M', 'M', 'M', 'M', 'M'),
            arrayOf('M', '.', '.', '.', '.', '.', '.', '.', '.', 'M', 'M'),
            arrayOf('M', '.', 'M', ' ', ' ', ' ', ' ', 'M', '.', '.', 'M'),
            arrayOf('M', '.', 'M', ' ', ' ', ' ', ' ', 'M', '.', 'M', 'M'),
            arrayOf('M', '.', 'M', 'M', 'M', 'M', 'M', 'M', '.', 'M', 'M'),
            arrayOf(' ', '.', '.', '.', ' ', '.', ' ', ' ', '.', '.', ' '),
            arrayOf(' ', '.', '.', '.', ' ', '.', 'M', 'M', '.', '.', ' '),
            arrayOf('M', '.', 'M', '.', 'M', '.', '.', '.', '.', 'M', 'M'),
            arrayOf(' ', '.', '.', '.', 'M', '.', 'M', 'M', '.', '.', ' '),
            arrayOf('M', '.', 'M', 'M', 'M', '.', 'M', 'M', '.', 'M', 'M'),
            arrayOf(' ', '.', '.', '.', 'M', '.', 'M', 'M', '.', '.', ' '),
            arrayOf('M', '.', 'M', '.', 'M', '.', '.', '.', '.', 'M', 'M'),
            arrayOf('M', '.', 'M', '.', ' ', '.', 'M', 'M', '.', 'M', 'M'),
            arrayOf('M', '.', ' ', '.', 'M', '.', '.', '.', '.', 'M', 'M'),
            arrayOf('M', '.', 'M', '.', 'M', '.', 'M', 'M', '.', 'M', 'M'),
            arrayOf('M', ' ', ' ', ' ', ' ', ' ', ' ', ' ', 'M', ' ', 'M')
        )

        fantomes = HashSet()

    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // fond en noir
        p1.color = Color.BLACK
        canvas.drawRect(0F, 0F, width.toFloat(), height.toFloat(), p1)

        // taille cellules
        val cellx = width.toFloat() / nCol
        val celly = height.toFloat() / nLig


        p1.color = Color.BLUE  // Couleur murs
        p2.color = Color.YELLOW  // Couleur pacgommes

        grille.forEachIndexed { y, row ->
            row.forEachIndexed { x, char ->
                if (char == 'M') {
                    val left = x * cellx
                    val top = y * celly
                    canvas.drawRect(left, top, left + cellx, top + celly, p1)
                }
                if (char == '.') {
                    val cx = x * cellx + (cellx / 2f)
                    val cy = y * celly + (celly / 2f)
                    canvas.drawCircle(cx, cy, 10f, p2)
                }
            }
        }

        // affiche Pacman
        if (bPacman == null) {
            bPacman = BitmapFactory.decodeResource(resources, R.drawable.pacman)
        }
        if (bPacman != null && pacman != null) {
            val x = pacman!!.x
            val y = pacman!!.y
            val dest = RectF(x * cellx, y * celly, (x + 1) * cellx, (y + 1) * celly)
            canvas.drawBitmap(bPacman!!, null, dest, null)
        }

        // affiche les fantomes
        if (bFantomes.isEmpty() && fantomes != null) {
            fantomes?.forEach { fantome ->
                val resourceId = resources.getIdentifier(fantome.nom, "drawable", context.packageName)
                if (resourceId != 0) {
                    val bitmap = BitmapFactory.decodeResource(resources, resourceId)
                    bFantomes[fantome.nom] = bitmap
                }
            }
        }

        if (bFantomes.isNotEmpty() && fantomes != null) {
            for (fantome in fantomes!!) {
                val bFantome = bFantomes[fantome.nom]
                if (bFantome != null) {
                    val x = fantome.x
                    val y = fantome.y
                    val dest = RectF(x * cellx, y * celly, (x + 1) * cellx, (y + 1) * celly)
                    canvas.drawBitmap(bFantome, null, dest, null)
                }
            }
        }
    }

    fun jeu() {
        if (joueur!!.nbVie > 0 && joueur!!.score != 67) {
            deplacerFantomes()
            toucherPacgomme()
            texteScore?.text = "Nombre de vie : ${joueur!!.nbVie}   Score : ${joueur!!.score}"
        }
        else if (joueur!!.score == 67) {
            Toast.makeText(context, "You win !!!", Toast.LENGTH_SHORT).show()
        }
        else {
            Toast.makeText(context, "Game Over", Toast.LENGTH_SHORT).show()
            timerHandler.removeCallbacks(updateTimerHandler)
        }
    }


    var timerHandler: Handler = Handler()

    var updateTimerHandler: Runnable = object : Runnable {
        override fun run() {
            timerHandler.postDelayed(this, 200)
            invalidate()
            jeu()
        }
    }
    fun startGame() {
        timerHandler.post(updateTimerHandler)
    }


    // si pacman croise un fantome, le joueur perd une vie
    fun toucherFantome() {
        for (fantome in fantomes!!) {
            if (pacman?.x == fantome.x && pacman?.y == fantome.y) {
                joueur?.nbVie--;
            }
        }
    }

    fun deplacerFantomes() {
        for (f in fantomes!!) {
            f.deplacer(grille, nCol, nLig)
        }

        toucherFantome()
    }



    fun toucherPacgomme() {
        if (grille[pacman!!.y][pacman!!.x] == '.') {
            grille[pacman!!.y][pacman!!.x] = ' ';
            joueur?.score++;
        }
    }
}
