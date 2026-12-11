package com.jotam.mispasos.ui

import com.jotam.mispasos.data.Prefs
import java.util.Locale

/*
 * "Motivación" para la pantalla de pasos, en dos estilos pedidos por el
 * usuario: sátira hiriente de despecho, y preguntas de confrontación
 * introspectiva ("¿Es esta la versión que quieres ser?"). Se adaptan al
 * género del perfil (las referencias a él/ella/esa persona) y rotan una
 * vez al día: 70 días sin repetir.
 */

private data class Tokens(
    val ex: String,      // "ella" / "él" / "esa persona"
    val exCap: String,   // con mayúscula inicial
    val aquella: String, // "aquella que nunca fue" / "aquel que..." / neutro
    val otro: String,    // "con otro" / "con otra" / "con alguien más"
    val verlx: String    // "verla feliz con otro" / "verlo feliz con otra" / neutro
)

private val ES_M = Tokens("ella", "Ella", "aquella que nunca fue", "con otro", "verla feliz con otro")
private val ES_F = Tokens("él", "Él", "aquel que nunca fue", "con otra", "verlo feliz con otra")
private val ES_N = Tokens(
    "esa persona", "Esa persona", "esa persona que nunca fue",
    "con alguien más", "ver a esa persona feliz con alguien más"
)

private val ES_PHRASES = listOf<(Tokens) -> String>(
    { t -> "Es hora de correr por ${t.aquella}." },
    { t -> "Mientras tú duermes, ${t.ex} está ${t.otro}. Tú, mínimo, camina." },
    { _ -> "Tu ex ya te superó. Tú todavía no superas ni los 5.000 pasos." },
    { t -> "Estos pasos no se van a dar solos, y ${t.ex} no va a volver. Solo una de esas dos cosas depende de ti." },
    { t -> "El sofá siempre estará ahí para ti. Ya es más de lo que ${t.ex} pudo decir." },
    { _ -> "Hoy toca sudar lo que anoche lloraste." },
    { _ -> "El cardio no cura el despecho, pero el despecho es el mejor pre-entreno del mundo." },
    { _ -> "Si caminaras todo lo que revisas su perfil, ya estarías en otro país." },
    { _ -> "Cada paso te aleja de la persona que eras cuando te dejaron." },
    { _ -> "Nadie viene a salvarte. Ponte los tenis." },
    { t -> "Tu meta de hoy te juzga en silencio. Igual que la familia de ${t.ex}, pero a la meta sí puedes callarla caminando." },
    { _ -> "Caminar es gratis, no te escribe a las 3 a.m. y nunca te deja en visto." },
    { t -> "${t.exCap} dijo: \"no eres tú, soy yo\". Tus 2.000 pasos de hoy dicen que sí eras tú." },
    { _ -> "Un edificio de 3 pisos no se sube solo. Y tú no vas a superarte sentado." },
    { t -> "Corre como si ${t.ex} te debiera plata." },
    { _ -> "La zona 2 quema grasa. Lástima que no queme recuerdos." },
    { _ -> "Tus tenis tienen menos kilómetros que tus excusas." },
    { _ -> "El que madruga... por lo menos no se queda en la cama pensando en su ex." },
    { t -> "Hoy no quieres caminar. ${t.exCap} tampoco quería seguir contigo, y mira cómo avanzó." },
    { _ -> "Tú y el sofá: tu única relación estable. Termínala." },
    { _ -> "10.000 pasos suenan imposibles, igual que \"te juro que voy a cambiar\". Al menos los pasos sí dependen de ti." },
    { _ -> "Tu teléfono lleva 4 horas de pantalla. Tus piernas, 400 pasos. Haz cuentas." },
    { _ -> "Camina rápido: la tristeza camina lento, pero te alcanza." },
    { _ -> "No es que la meta sea alta. Es que tú llevas demasiado tiempo sentado." },
    { t -> "Tu ritmo cardíaco solo sube cuando ${t.ex} sube historias. Hoy lo vamos a subir de otra forma." },
    { _ -> "Alguien que conoces está entrenando ahora mismo. Por eso está mejor que tú." },
    { _ -> "\"Mañana empiezo\" — tú, desde 2019." },
    { _ -> "Las endorfinas son gratis. El terapeuta no. Camina." },
    { _ -> "Nadie te va a extrañar por quedarte en casa. Literalmente nadie." },
    { _ -> "Si llorar quemara calorías, ya serías fitness. No quema: camina." },
    { _ -> "El colchón te está manipulando. Sal también de esa relación." },
    { t -> "${t.exCap} no va a ver tus pasos. Pero tú sí, y últimamente dan vergüenza." },
    { _ -> "El espejo no te critica: te hace un resumen. Edítalo caminando." },
    { _ -> "Dicen que el tiempo lo cura todo. Mentira: el tiempo más 10.000 pasos diarios." },
    { _ -> "Tu zona de confort tiene forma de sillón y huele a derrota." },
    { _ -> "Las escaleras te están esperando. El ascensor es del enemigo." },
    { _ -> "Scrollear no es cardio, por más rápido que muevas el dedo." },
    { _ -> "Tienes tiempo para una serie de 8 horas, pero no para 30 minutos de pasos. Interesante." },
    { t -> "${t.exCap} salió adelante sin ti. Tú no puedes ni salir de la casa." },
    { t -> "El primer paso es el más difícil. Los otros 9.999 duelen menos que ${t.verlx}." },
    { _ -> "Corre: es más barato que la terapia y más digno que rogar." },
    { _ -> "Hazlo por el tú de diciembre. Al de ahora ya lo dimos por perdido." },
    { t -> "La motivación se fue con ${t.ex}. La disciplina sigue aquí: úsala." },
    { _ -> "Ningún paso te va a devolver lo que perdiste, pero 10.000 al día te devuelven la dignidad." },
    { _ -> "Deja de mirar el techo. El techo no te va a poner en forma ni te va a pedir perdón." },
    { _ -> "Suda hoy para no llorar en la foto de diciembre." },
    { _ -> "Un \"te extraño\" no quema calorías. Un paso sí. Elige mejor tus movimientos." },
    { _ -> "¿Te cansa caminar? Imagina cargar tus excusas todo el día... ah no, eso ya lo haces." },
    { _ -> "De tanto stalkear ya deberías tener los dedos fitness. Ahora sigue con las piernas." },
    { _ -> "Camina 10 minutos. Si no te gusta, vuelve a tu tristeza: ahí sigue esperándote." },
    // Confrontación introspectiva
    { _ -> "¿Estás seguro de que sin cumplir llegarás a donde quieres estar?" },
    { _ -> "¿Es esta la versión de ti que querías ser?" },
    { _ -> "¿Cuántos \"mañana\" llevas gastados? ¿Y cuántos crees que te quedan?" },
    { _ -> "Si hoy fuera tu último intento, ¿lo tratarías así?" },
    { _ -> "¿Qué le dirías a alguien que te tratara como tú te tratas?" },
    { _ -> "El tú de dentro de 5 años está viendo lo que haces hoy. ¿Orgullo o vergüenza?" },
    { _ -> "¿De verdad estás cansado, o solo estás cómodo?" },
    { _ -> "¿Hace cuánto vienes diciendo que vas a empezar? Exacto." },
    { _ -> "Nadie más va a vivir tu vida. ¿Piensas dejarla así?" },
    { _ -> "¿Qué te da más miedo: el esfuerzo, o descubrir de lo que eres capaz?" },
    { _ -> "Si tu cuerpo hablara, ¿te daría las gracias o te pediría explicaciones?" },
    { _ -> "Hoy vas a gastar el día de todos modos. ¿En qué?" },
    { _ -> "¿Te imaginas dónde estarías si no hubieras parado la última vez?" },
    { _ -> "La disciplina pesa gramos. El arrepentimiento pesa toneladas. ¿Cuál cargas hoy?" },
    { _ -> "No necesitas más tiempo. Necesitas decidir. ¿Cuándo?" },
    { _ -> "¿Qué versión de ti se acuesta hoy: la que cumplió o la que se excusó?" },
    { _ -> "Las promesas que te haces a ti también cuentan. ¿Cuántas has roto esta semana?" },
    { _ -> "¿Sigues esperando motivación? La motivación llega caminando, no esperando." },
    { _ -> "Un año tiene 365 oportunidades. ¿Cuántas llevas desperdiciadas?" },
    { _ -> "Sé honesto: si no cambias nada, ¿qué esperas que cambie?" }
)

private val EN_PHRASES = listOf(
    "Time to run for the one who never was.",
    "While you sleep, your ex is with someone else. The least you can do is walk.",
    "Your ex already moved on. You can't even move past 5,000 steps.",
    "These steps won't take themselves, and your ex isn't coming back. Only one of those is up to you.",
    "The couch will always be there for you. That's more than your ex could say.",
    "Time to sweat out what you cried last night.",
    "Cardio doesn't cure heartbreak, but heartbreak is the world's best pre-workout.",
    "If you walked as much as you check their profile, you'd be in another country by now.",
    "Every step takes you further from who you were when they left.",
    "Nobody is coming to save you. Put the shoes on.",
    "Your step goal judges you in silence. Like your ex's family — but the goal you can shut up by walking.",
    "Walking is free, never texts you at 3 a.m., and doesn't leave you on read.",
    "\"It's not you, it's me\", they said. Today's 2,000 steps say it was you.",
    "A 3-story building doesn't climb itself. And you won't get over anything sitting down.",
    "Run like your ex owes you money.",
    "Zone 2 burns fat. Shame it doesn't burn memories.",
    "Your shoes have fewer kilometers on them than your excuses.",
    "Early risers... at least don't lie in bed thinking about their ex.",
    "You don't feel like walking today. Your ex didn't feel like staying either, and look how far they got.",
    "You and the couch: your only stable relationship. End it.",
    "10,000 steps sound impossible, just like \"I swear I'll change\". At least the steps are up to you.",
    "Your phone has 4 hours of screen time. Your legs, 400 steps. Do the math.",
    "Walk fast: sadness walks slowly, but it catches up.",
    "The goal isn't too high. You've just been sitting too long.",
    "Your heart rate only spikes when your ex posts a story. Today we raise it another way.",
    "Someone you know is training right now. That's why they're doing better than you.",
    "\"I'll start tomorrow\" — you, since 2019.",
    "Endorphins are free. The therapist isn't. Walk.",
    "Nobody will miss you for staying home. Literally nobody.",
    "If crying burned calories, you'd be shredded by now. It doesn't: walk.",
    "Your mattress is manipulating you. Leave that relationship too.",
    "Your ex won't see your steps. But you will, and lately they're embarrassing.",
    "The mirror isn't criticizing you: it's giving you a summary. Edit it by walking.",
    "They say time heals everything. Lie: time plus 10,000 daily steps.",
    "Your comfort zone is shaped like a couch and smells like defeat.",
    "The stairs are waiting for you. The elevator works for the enemy.",
    "Scrolling isn't cardio, no matter how fast you move your finger.",
    "You have time for an 8-hour series, but not 30 minutes of steps. Interesting.",
    "Your ex moved on without you. You can't even move out of the house.",
    "The first step is the hardest. The other 9,999 hurt less than seeing them happy with someone else.",
    "Run: it's cheaper than therapy and more dignified than begging.",
    "Do it for December you. Current you is already a lost cause.",
    "Motivation left with your ex. Discipline is still here: use it.",
    "No step will bring back what you lost, but 10,000 a day bring back your dignity.",
    "Stop staring at the ceiling. It won't get you in shape and it won't apologize either.",
    "Sweat today so you don't cry in the December photo.",
    "An \"I miss you\" burns zero calories. A step doesn't. Choose your moves better.",
    "Walking tires you? Imagine carrying your excuses all day... oh wait, you already do.",
    "With all that stalking your fingers must be shredded. Now do the legs.",
    "Walk for 10 minutes. If you don't like it, your sadness will still be there waiting.",
    // Introspective confrontation
    "Are you sure you'll get where you want to be without showing up?",
    "Is this the version of yourself you wanted to be?",
    "How many \"tomorrows\" have you spent? And how many do you think you have left?",
    "If today were your last chance, would you treat it like this?",
    "What would you say to someone who treated you the way you treat yourself?",
    "The you of 5 years from now is watching what you do today. Pride or shame?",
    "Are you really tired, or just comfortable?",
    "How long have you been saying you'll start? Exactly.",
    "Nobody else is going to live your life. Are you leaving it like this?",
    "What scares you more: the effort, or finding out what you're capable of?",
    "If your body could talk, would it thank you or ask for explanations?",
    "You're going to spend today anyway. On what?",
    "Can you imagine where you'd be if you hadn't stopped last time?",
    "Discipline weighs grams. Regret weighs tons. Which one are you carrying today?",
    "You don't need more time. You need to decide. When?",
    "Which version of you goes to bed tonight: the one who showed up or the one who made excuses?",
    "Promises to yourself count too. How many have you broken this week?",
    "Still waiting for motivation? Motivation shows up while walking, not while waiting.",
    "A year has 365 chances. How many have you wasted so far?",
    "Be honest: if you change nothing, what do you expect to change?"
)

/** Frase del día, adaptada al género del perfil. Rota con el día del calendario. */
fun roastOfTheDay(gender: Int, epochDay: Long, locale: Locale): String {
    if (locale.language == "en") {
        val i = (((epochDay % EN_PHRASES.size) + EN_PHRASES.size) % EN_PHRASES.size).toInt()
        return EN_PHRASES[i]
    }
    val t = when (gender) {
        Prefs.GENDER_MALE -> ES_M
        Prefs.GENDER_FEMALE -> ES_F
        else -> ES_N
    }
    val i = (((epochDay % ES_PHRASES.size) + ES_PHRASES.size) % ES_PHRASES.size).toInt()
    return ES_PHRASES[i](t)
}
