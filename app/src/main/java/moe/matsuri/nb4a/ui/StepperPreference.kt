package moe.matsuri.nb4a.ui

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import io.nekohasekai.sagernet.R

// Stepper for the race edition: "− value +" buttons around the number.
// No keyboard input; each tap changes the race concurrency by one.
class StepperPreference @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : Preference(context, attrs) {

    companion object {
        const val MIN_VALUE = 1
        const val MAX_VALUE = 20
        const val DEFAULT_VALUE = 3
    }

    var value: Int = DEFAULT_VALUE
        private set

    init {
        widgetLayoutResource = R.layout.layout_stepper_preference
        isSelectable = false
    }

    override fun onSetInitialValue(defaultValue: Any?) {
        value = getPersistedString(defaultValue?.toString() ?: DEFAULT_VALUE.toString())
            ?.toIntOrNull()?.coerceIn(MIN_VALUE, MAX_VALUE) ?: DEFAULT_VALUE
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        val number = holder.findViewById(R.id.stepper_value) as TextView
        number.text = value.toString()
        val minus = holder.findViewById(R.id.stepper_minus)
        val plus = holder.findViewById(R.id.stepper_plus)
        minus.alpha = if (value <= MIN_VALUE) 0.3f else 1f
        plus.alpha = if (value >= MAX_VALUE) 0.3f else 1f
        minus.setOnClickListener { step(-1) }
        plus.setOnClickListener { step(1) }
    }

    private fun step(delta: Int) {
        val newValue = (value + delta).coerceIn(MIN_VALUE, MAX_VALUE)
        if (newValue == value) return
        if (callChangeListener(newValue.toString())) {
            value = newValue
            persistString(newValue.toString())
            notifyChanged()
        }
    }

}
