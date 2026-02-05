package com.example.poo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.resourceinspection.annotation.Attribute
//import Toast
import android.widget.Toast


class Image(context : Context, Attrs : AttributeSet) : View(context, Attrs) {
    val b : Bitmap
    var xPacman : Float = 0.0f
    var yPacman : Float = 0.0f
    var timerHandler: Handler = Handler()
    val accelerometre: Sensor
    var pencheH =0
    var pencheV =0
    var penche =0

    val mSensorEventListener: SensorEventListener = object :
        SensorEventListener {
        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
        override fun onSensorChanged(sensorEvent: SensorEvent) {
// Que faire en cas d'évènements sur le capteur ?
            pencheH = -sensorEvent.values[0].toInt()
            pencheV = sensorEvent.values[1].toInt()
            penche = pencheH * pencheH + pencheV * pencheV
            Log.i("accelero", "penche "+ penche)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x2: Float
        val y2: Float
        val dx: Float
        val dy: Float
        var direction : String

        when (event.getAction()) {
            MotionEvent.ACTION_DOWN -> {
                xPacman = event.getX()
                yPacman = event.getY()
                Log.i("touchPad", "appuyé")
            }
            MotionEvent.ACTION_UP -> {
                x2 = event.getX()
                y2 = event.getY()
                dx = x2 - xPacman
                dy = y2 - yPacman
                if (Math.abs(dx) > Math.abs(dy)) {
                    if (dx > 0)
                        direction = "right"
                    else
                        direction = "left"
                }
                else {
                    if (dy > 0)
                        direction = "down"
                    else
                        direction = "up"
                }
                Log.i("touchPad", "laché " + direction);
                Log.i("touchPad", "dx = " + dx + "; dy = " + dy);
            }
        }
        return true
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val p = Paint()
        /*définir la couleur de l’objet de dessin */
        p.color = Color.GREEN
        /*définir son style en remplissage*/
        p.style = Paint.Style.FILL
        /*dessiner un rectangle qui occupe la totalité du View*/
        canvas.drawRect(0F, 0F, width.toFloat(), height.toFloat(), p)
        /*définir une autre couleur pour dessiner un texte*/
        p.color = Color.RED
        /*définir la taille du texte*/
        p.textSize = 80f
        /*définir le centre du texte comme étant son origine*/
        p.textAlign = Paint.Align.CENTER
        /*dessiner le texte en positionnant son origine au centre du
        View */
        val texte = "Pacman"
        //canvas.drawText(texte, xPacman, yPacman, p);
        canvas.drawBitmap(b, xPacman, yPacman, p)

    }

    var updateTimerThread: Runnable = object : Runnable {
        override fun run() {
            timerHandler.postDelayed(this, 100)
            invalidate() // appel de onDraw pour redessiner
        }
    }

    init {
        b = BitmapFactory.decodeResource(getResources(), R.drawable.pacman)
        timerHandler.postDelayed(updateTimerThread, 10);
        /* accelerometre */
        val m = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometre = m.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)!!
        m.registerListener(mSensorEventListener, accelerometre, SensorManager.SENSOR_DELAY_UI);
    }


}