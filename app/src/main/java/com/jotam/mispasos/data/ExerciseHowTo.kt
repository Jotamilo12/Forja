package com.jotam.mispasos.data

import java.net.URLEncoder
import java.util.Locale

/**
 * Guía "¿Cómo se hace?" de cada ejercicio del catálogo: técnica en 3 pasos
 * y un consejo, escritos para quien pisa el gimnasio por primera vez.
 * Todo el texto vive en la app (sin internet); el botón de video abre
 * YouTube en la app externa, así FORJA sigue sin pedir permisos.
 */
object ExerciseHowTo {

    private class Guide(val es: String, val en: String, val tipEs: String, val tipEn: String)

    private val GUIDES: Map<String, Guide> = mapOf(
        // ── Pecho ──
        "bench" to Guide(
            es = "Túmbate en el banco con los pies firmes en el suelo y agarra la barra un poco más ancho que los hombros.\n" +
                "Baja la barra despacio hasta rozar el pecho, con los codos a unos 45 grados del cuerpo.\n" +
                "Empuja la barra hacia arriba hasta estirar los brazos, soltando el aire al subir.",
            en = "Lie on the bench with your feet flat on the floor and grip the bar slightly wider than your shoulders.\n" +
                "Lower the bar slowly until it touches your chest, elbows about 45 degrees from your body.\n" +
                "Press the bar back up until your arms are straight, breathing out as you push.",
            tipEs = "No rebotes la barra en el pecho ni despegues los glúteos del banco; si vas al fallo, pide que alguien te asista.",
            tipEn = "Don't bounce the bar off your chest or lift your hips off the bench; ask for a spotter if going close to failure."
        ),
        "incline" to Guide(
            es = "Ajusta el banco a unos 30–45 grados y agarra la barra un poco más ancho que los hombros.\n" +
                "Baja la barra controlada hasta la parte alta del pecho, cerca de las clavículas.\n" +
                "Empuja hacia arriba hasta estirar los brazos, sin arquear la espalda baja.",
            en = "Set the bench to about 30–45 degrees and grip the bar slightly wider than your shoulders.\n" +
                "Lower the bar under control to your upper chest, near the collarbones.\n" +
                "Press back up until your arms are straight, without arching your lower back.",
            tipEs = "Si inclinas el banco más de 45 grados, el trabajo se va al hombro en vez del pecho.",
            tipEn = "If the bench is steeper than 45 degrees, the work shifts to your shoulders instead of your chest."
        ),
        "declinebench" to Guide(
            es = "Túmbate en el banco declinado con las piernas bien sujetas en los rodillos.\n" +
                "Baja la barra controlada hasta la parte baja del pecho.\n" +
                "Empuja hacia arriba hasta estirar los brazos, con las muñecas rectas.",
            en = "Lie on the decline bench with your legs secured under the pads.\n" +
                "Lower the bar under control to your lower chest.\n" +
                "Press back up until your arms are straight, keeping your wrists neutral.",
            tipEs = "Pide ayuda para sacar y devolver la barra: en declinado es fácil perder el control al inicio.",
            tipEn = "Ask for help unracking and racking the bar: it's easy to lose control at the start on a decline."
        ),
        "dbpress" to Guide(
            es = "Túmbate con una mancuerna en cada mano a la altura del pecho, palmas hacia adelante.\n" +
                "Empuja las mancuernas hacia arriba hasta casi juntarlas sobre el pecho.\n" +
                "Bájalas despacio hasta que los codos queden un poco por debajo del banco.",
            en = "Lie down with a dumbbell in each hand at chest height, palms facing forward.\n" +
                "Press the dumbbells up until they almost touch above your chest.\n" +
                "Lower them slowly until your elbows drop just below the bench.",
            tipEs = "Empieza con poco peso: controlar la bajada de las mancuernas cuesta más que empujarlas.",
            tipEn = "Start light: controlling the dumbbells on the way down is harder than pressing them up."
        ),
        "machinepress" to Guide(
            es = "Ajusta el asiento para que las agarraderas queden a la altura de la mitad del pecho.\n" +
                "Empuja las agarraderas al frente hasta casi estirar los brazos.\n" +
                "Regresa despacio sin dejar que las placas choquen entre repeticiones.",
            en = "Adjust the seat so the handles line up with mid-chest.\n" +
                "Push the handles forward until your arms are almost straight.\n" +
                "Return slowly without letting the plates slam between reps.",
            tipEs = "Mantén la espalda y la cabeza pegadas al respaldo durante todo el movimiento.",
            tipEn = "Keep your back and head against the pad through the whole movement."
        ),
        "pecdeck" to Guide(
            es = "Ajusta el asiento para que las manos o antebrazos queden a la altura del pecho.\n" +
                "Junta los brazos al frente apretando el pecho al final.\n" +
                "Abre despacio hasta sentir un estiramiento suave, sin forzar el hombro.",
            en = "Adjust the seat so your hands or forearms sit at chest height.\n" +
                "Bring your arms together in front, squeezing your chest at the end.\n" +
                "Open slowly until you feel a gentle stretch, without straining the shoulder.",
            tipEs = "No abras más allá de donde tu hombro esté cómodo: el estiramiento debe ser suave, nunca doloroso.",
            tipEn = "Don't open past a comfortable range: the stretch should be gentle, never painful."
        ),
        "cablefly" to Guide(
            es = "Coloca las poleas a la altura del pecho, toma un agarre en cada mano y da un paso al frente.\n" +
                "Con los codos un poco flexionados, junta las manos al frente en un arco amplio.\n" +
                "Regresa despacio hasta sentir el estiramiento en el pecho.",
            en = "Set the pulleys at chest height, grab a handle in each hand and step forward.\n" +
                "With elbows slightly bent, bring your hands together in a wide arc.\n" +
                "Return slowly until you feel the stretch in your chest.",
            tipEs = "Los codos mantienen la misma flexión todo el tiempo: si se doblan y estiran, se vuelve un press.",
            tipEn = "Keep the same slight elbow bend throughout: if the elbows bend and extend, it becomes a press."
        ),
        "dips" to Guide(
            es = "Sujétate en las paralelas con los brazos estirados y el cuerpo inclinado un poco al frente.\n" +
                "Baja flexionando los codos hasta que los hombros queden a la altura de los codos.\n" +
                "Empuja hacia arriba hasta estirar los brazos, sin balancear las piernas.",
            en = "Support yourself on the bars with straight arms, leaning slightly forward.\n" +
                "Lower by bending your elbows until your shoulders reach elbow height.\n" +
                "Push back up to straight arms without swinging your legs.",
            tipEs = "Si aún no sales con tu peso, usa la máquina de fondos asistidos o una banda elástica.",
            tipEn = "If you can't do them with bodyweight yet, use the assisted dip machine or a resistance band."
        ),
        "pushup" to Guide(
            es = "Apoya las manos un poco más anchas que los hombros, con el cuerpo en línea recta de cabeza a talones.\n" +
                "Baja el pecho casi hasta el suelo con los codos a unos 45 grados.\n" +
                "Empuja el suelo hasta estirar los brazos, manteniendo el abdomen apretado.",
            en = "Place your hands slightly wider than your shoulders, body in a straight line from head to heels.\n" +
                "Lower your chest almost to the floor, elbows about 45 degrees out.\n" +
                "Push the floor away until your arms are straight, keeping your core tight.",
            tipEs = "Si te cuesta, apoya las rodillas; lo importante es no dejar caer la cadera.",
            tipEn = "If it's too hard, drop to your knees; the key is not letting your hips sag."
        ),
        "smithbench" to Guide(
            es = "Coloca el banco de modo que la barra guiada baje al centro del pecho.\n" +
                "Gira las muñecas para desbloquear la barra y bájala despacio al pecho.\n" +
                "Empuja hacia arriba y, al terminar la serie, gira la barra para engancharla.",
            en = "Position the bench so the guided bar comes down to mid-chest.\n" +
                "Rotate your wrists to unhook the bar and lower it slowly to your chest.\n" +
                "Press back up and, when the set is done, rotate the bar to re-hook it.",
            tipEs = "Aprende dónde están los topes de seguridad de la máquina antes de empezar.",
            tipEn = "Learn where the machine's safety stops are before you start."
        ),
        "inclinedb" to Guide(
            es = "Ajusta el banco a 30–45 grados y lleva las mancuernas a la altura de la parte alta del pecho.\n" +
                "Empuja hacia arriba hasta casi juntarlas sobre la cara.\n" +
                "Baja despacio abriendo los codos a unos 45 grados del cuerpo.",
            en = "Set the bench to 30–45 degrees and hold the dumbbells at upper-chest height.\n" +
                "Press up until they almost touch above your face.\n" +
                "Lower slowly, elbows about 45 degrees from your body.",
            tipEs = "Impulsa las mancuernas con las rodillas al acostarte: te ahorra energía y hombros.",
            tipEn = "Kick the dumbbells up with your knees as you lie back: it saves energy and your shoulders."
        ),
        "dbfly" to Guide(
            es = "Túmbate con las mancuernas sobre el pecho, palmas enfrentadas y codos un poco flexionados.\n" +
                "Abre los brazos en arco hasta sentir el estiramiento en el pecho.\n" +
                "Junta las mancuernas por el mismo camino, como abrazando un árbol.",
            en = "Lie down with the dumbbells above your chest, palms facing each other, elbows slightly bent.\n" +
                "Open your arms in an arc until you feel a stretch in your chest.\n" +
                "Bring the dumbbells back together along the same path, like hugging a tree.",
            tipEs = "Usa menos peso del que crees: aquí manda el estiramiento controlado, no la carga.",
            tipEn = "Use less weight than you think: the controlled stretch matters more than the load."
        ),
        "lowcablefly" to Guide(
            es = "Coloca las poleas en la posición más baja y toma un agarre en cada mano.\n" +
                "Con los codos un poco flexionados, sube las manos al frente hasta la altura de la cara.\n" +
                "Baja despacio por el mismo camino hasta sentir el estiramiento.",
            en = "Set the pulleys at the lowest position and grab a handle in each hand.\n" +
                "With elbows slightly bent, raise your hands forward up to face height.\n" +
                "Lower slowly along the same path until you feel the stretch.",
            tipEs = "Este ángulo trabaja el pecho superior: sube en diagonal, no en vertical.",
            tipEn = "This angle targets the upper chest: move diagonally up, not straight up."
        ),
        "crossover" to Guide(
            es = "Coloca las poleas arriba, toma los agarres y da un paso al frente con el tronco un poco inclinado.\n" +
                "Lleva las manos hacia abajo y al frente hasta cruzarlas ligeramente.\n" +
                "Regresa despacio controlando el tirón de las poleas.",
            en = "Set the pulleys high, grab the handles and step forward with a slight torso lean.\n" +
                "Bring your hands down and forward until they slightly cross.\n" +
                "Return slowly, controlling the pull of the cables.",
            tipEs = "Aprieta el pecho un segundo cuando las manos se cruzan: ahí está el trabajo.",
            tipEn = "Squeeze your chest for a second when your hands cross: that's where the work happens."
        ),
        "inclinemachine" to Guide(
            es = "Ajusta el asiento para que las agarraderas queden a la altura de la parte alta del pecho.\n" +
                "Empuja al frente y arriba hasta casi estirar los brazos.\n" +
                "Regresa despacio manteniendo la espalda pegada al respaldo.",
            en = "Adjust the seat so the handles sit at upper-chest height.\n" +
                "Press forward and up until your arms are almost straight.\n" +
                "Return slowly, keeping your back against the pad.",
            tipEs = "Prueba el recorrido sin peso primero para encontrar la altura de asiento cómoda.",
            tipEn = "Try the movement with no weight first to find a comfortable seat height."
        ),
        "floorpress" to Guide(
            es = "Túmbate en el suelo con las rodillas flexionadas y las mancuernas sobre el pecho.\n" +
                "Baja despacio hasta que los codos toquen suavemente el suelo.\n" +
                "Haz una pausa breve y empuja hacia arriba hasta estirar los brazos.",
            en = "Lie on the floor with knees bent and dumbbells above your chest.\n" +
                "Lower slowly until your elbows gently touch the floor.\n" +
                "Pause briefly, then press back up to straight arms.",
            tipEs = "No dejes caer los codos contra el suelo: apóyalos suaves, con control.",
            tipEn = "Don't crash your elbows into the floor: touch down softly, with control."
        ),
        "pullover" to Guide(
            es = "Túmbate en el banco y sujeta una mancuerna con ambas manos sobre el pecho.\n" +
                "Con los codos casi rectos, baja la mancuerna por detrás de la cabeza hasta sentir el estiramiento.\n" +
                "Regresa por el mismo arco hasta que quede sobre el pecho.",
            en = "Lie on the bench holding one dumbbell with both hands above your chest.\n" +
                "With elbows nearly straight, lower the dumbbell back behind your head until you feel a stretch.\n" +
                "Bring it back along the same arc until it's above your chest.",
            tipEs = "Agarra bien la mancuerna con ambas palmas bajo el disco superior: va a viajar sobre tu cara.",
            tipEn = "Grip the dumbbell securely with both palms under the top plate: it travels over your face."
        ),
        "weightedpushup" to Guide(
            es = "Pide que te coloquen un disco en la espalda alta o ponte un chaleco lastrado.\n" +
                "Baja el pecho casi hasta el suelo con el cuerpo en línea recta.\n" +
                "Empuja hasta estirar los brazos manteniendo el abdomen firme.",
            en = "Have someone place a plate on your upper back, or wear a weighted vest.\n" +
                "Lower your chest almost to the floor, body in a straight line.\n" +
                "Push back up to straight arms, keeping your core braced.",
            tipEs = "Domina primero 15–20 flexiones limpias con tu peso antes de añadir lastre.",
            tipEn = "Master 15–20 clean bodyweight push-ups before adding load."
        ),
        "declinedb" to Guide(
            es = "Túmbate en el banco declinado con las piernas sujetas y las mancuernas a la altura del pecho bajo.\n" +
                "Empuja hacia arriba hasta casi juntar las mancuernas.\n" +
                "Baja despacio hasta que los codos pasen un poco la línea del cuerpo.",
            en = "Lie on the decline bench with your legs secured, dumbbells at lower-chest height.\n" +
                "Press up until the dumbbells almost touch.\n" +
                "Lower slowly until your elbows drop just past your body line.",
            tipEs = "Pide que te alcancen las mancuernas una vez acostado: subirlas tú en declinado es incómodo y arriesgado.",
            tipEn = "Have someone hand you the dumbbells once you're lying down: getting them up yourself on a decline is awkward and risky."
        ),
        // ── Espalda ──
        "pullup" to Guide(
            es = "Cuélgate de la barra con las palmas hacia adelante, un poco más ancho que los hombros.\n" +
                "Sube tirando con la espalda hasta que la barbilla pase la barra.\n" +
                "Baja despacio hasta estirar casi del todo los brazos.",
            en = "Hang from the bar with palms facing away, slightly wider than your shoulders.\n" +
                "Pull up with your back until your chin clears the bar.\n" +
                "Lower slowly until your arms are almost fully straight.",
            tipEs = "Nada de balanceos: si aún no sale, usa la máquina asistida o bandas elásticas.",
            tipEn = "No swinging: if you can't do one yet, use the assisted machine or resistance bands."
        ),
        "assistpullup" to Guide(
            es = "Selecciona el contrapeso, sube a la plataforma y apoya las rodillas en el cojín.\n" +
                "Agarra la barra ancho y sube hasta que la barbilla pase la barra.\n" +
                "Baja despacio hasta estirar los brazos, sin dejarte caer.",
            en = "Select the counterweight, step up and rest your knees on the pad.\n" +
                "Grip the bar wide and pull up until your chin clears the bar.\n" +
                "Lower slowly to straight arms without dropping.",
            tipEs = "En esta máquina, MÁS peso = MÁS ayuda: si no llegas arriba, sube el número de placas.",
            tipEn = "On this machine, MORE weight = MORE help: if you can't reach the top, add plates."
        ),
        "bbrow" to Guide(
            es = "Con la barra en las manos, flexiona un poco las rodillas e inclina el tronco casi paralelo al suelo, espalda recta.\n" +
                "Tira de la barra hacia el ombligo llevando los codos atrás.\n" +
                "Baja despacio hasta estirar los brazos sin redondear la espalda.",
            en = "Holding the bar, bend your knees slightly and hinge your torso until nearly parallel to the floor, back flat.\n" +
                "Row the bar to your belly button, driving your elbows back.\n" +
                "Lower slowly to straight arms without rounding your back.",
            tipEs = "La espalda se mantiene recta como una tabla: si se redondea, baja el peso.",
            tipEn = "Keep your back flat like a board: if it rounds, lower the weight."
        ),
        "tbarrow" to Guide(
            es = "Colócate a horcajadas sobre la barra, flexiona las rodillas e inclina el tronco con la espalda recta.\n" +
                "Tira del agarre hacia el pecho llevando los codos atrás.\n" +
                "Baja despacio hasta estirar los brazos.",
            en = "Straddle the bar, bend your knees and hinge your torso with a flat back.\n" +
                "Pull the handle to your chest, driving your elbows back.\n" +
                "Lower slowly until your arms are straight.",
            tipEs = "Empuja el pecho contra el aire, como sacando pecho: eso mantiene la espalda segura.",
            tipEn = "Keep your chest proud throughout: that keeps your back safe."
        ),
        "latpulldown" to Guide(
            es = "Siéntate con los muslos bien sujetos bajo los cojines y agarra la barra ancho.\n" +
                "Tira de la barra hasta la parte alta del pecho, sacando pecho.\n" +
                "Deja subir la barra despacio hasta estirar los brazos.",
            en = "Sit with your thighs secured under the pads and grip the bar wide.\n" +
                "Pull the bar down to your upper chest, chest up.\n" +
                "Let the bar rise slowly until your arms are straight.",
            tipEs = "Siempre al pecho, nunca detrás de la nuca; y no te tumbes hacia atrás para hacer trampa.",
            tipEn = "Always to the chest, never behind the neck; and don't lean way back to cheat."
        ),
        "cablerow" to Guide(
            es = "Siéntate con los pies en los apoyos y las rodillas un poco flexionadas, espalda recta.\n" +
                "Tira del agarre hacia el abdomen llevando los hombros atrás.\n" +
                "Regresa despacio dejando que los brazos se estiren del todo.",
            en = "Sit with your feet on the platform, knees slightly bent, back straight.\n" +
                "Pull the handle to your stomach, drawing your shoulders back.\n" +
                "Return slowly, letting your arms fully extend.",
            tipEs = "El tronco se queda casi quieto: no te columpies adelante y atrás con cada repetición.",
            tipEn = "Your torso stays almost still: don't rock back and forth with each rep."
        ),
        "machinerow" to Guide(
            es = "Ajusta el asiento y apoya el pecho en el cojín delantero.\n" +
                "Tira de las agarraderas hacia ti llevando los codos atrás.\n" +
                "Regresa despacio hasta estirar los brazos sin soltar el pecho del apoyo.",
            en = "Adjust the seat and rest your chest on the front pad.\n" +
                "Pull the handles toward you, driving your elbows back.\n" +
                "Return slowly to straight arms without lifting your chest off the pad.",
            tipEs = "Si el pecho se despega del cojín al tirar, estás usando impulso: baja el peso.",
            tipEn = "If your chest comes off the pad as you pull, you're using momentum: lower the weight."
        ),
        "dbrow" to Guide(
            es = "Apoya la mano y la rodilla del mismo lado en el banco, espalda recta y paralela al suelo.\n" +
                "Tira de la mancuerna hacia la cadera llevando el codo pegado al cuerpo.\n" +
                "Baja despacio hasta estirar el brazo sin girar el tronco.",
            en = "Place one hand and the same-side knee on the bench, back flat and parallel to the floor.\n" +
                "Row the dumbbell toward your hip, elbow close to your body.\n" +
                "Lower slowly to a straight arm without twisting your torso.",
            tipEs = "Tira hacia la cadera, no hacia el hombro: así trabaja la espalda y no el brazo.",
            tipEn = "Pull toward your hip, not your shoulder: that works the back, not just the arm."
        ),
        "deadlift" to Guide(
            es = "Pies al ancho de cadera, barra sobre el medio del pie; agáchate y agárrala justo por fuera de las piernas.\n" +
                "Con la espalda recta y el pecho arriba, empuja el suelo con las piernas y estira la cadera.\n" +
                "Baja la barra por el mismo camino, pegada a las piernas, hasta el suelo.",
            en = "Feet hip-width, bar over mid-foot; squat down and grip it just outside your legs.\n" +
                "With a flat back and chest up, push the floor away with your legs and stand tall.\n" +
                "Lower the bar along the same path, close to your legs, back to the floor.",
            tipEs = "Empieza ligero y aprende el patrón: la barra siempre pegada al cuerpo y la espalda siempre recta.",
            tipEn = "Start light and learn the pattern: bar always close to your body, back always flat."
        ),
        "backext" to Guide(
            es = "Ajusta el banco romano para que el cojín quede justo bajo la cadera.\n" +
                "Baja el tronco doblándote por la cadera con la espalda recta.\n" +
                "Sube hasta que el cuerpo forme una línea recta, apretando glúteos y lumbares.",
            en = "Adjust the roman chair so the pad sits just below your hips.\n" +
                "Lower your torso by hinging at the hips with a flat back.\n" +
                "Rise until your body forms a straight line, squeezing glutes and lower back.",
            tipEs = "Sube solo hasta la línea recta: arquearte de más no suma y castiga la lumbar.",
            tipEn = "Only rise to a straight line: overextending adds nothing and stresses the lower back."
        ),
        "chinup" to Guide(
            es = "Cuélgate de la barra con las palmas hacia ti, manos al ancho de los hombros.\n" +
                "Sube tirando con espalda y bíceps hasta que la barbilla pase la barra.\n" +
                "Baja despacio hasta estirar casi del todo los brazos.",
            en = "Hang from the bar with palms facing you, hands shoulder-width apart.\n" +
                "Pull up with your back and biceps until your chin clears the bar.\n" +
                "Lower slowly until your arms are almost fully straight.",
            tipEs = "Suele salir antes que la dominada normal: es un buen punto de partida para novatos.",
            tipEn = "It usually comes before the regular pull-up: a great starting point for beginners."
        ),
        "straightarm" to Guide(
            es = "De pie frente a la polea alta, agarra la barra con los brazos casi rectos.\n" +
                "Lleva la barra en arco hasta tocar los muslos, sin doblar los codos.\n" +
                "Deja subir despacio hasta sentir el estiramiento en los dorsales.",
            en = "Stand facing the high pulley and grip the bar with nearly straight arms.\n" +
                "Sweep the bar down in an arc to your thighs without bending your elbows.\n" +
                "Let it rise slowly until you feel a stretch in your lats.",
            tipEs = "Piensa en empujar la barra hacia abajo con las axilas: así sientes el dorsal.",
            tipEn = "Think of pushing the bar down with your armpits: that's how you feel the lats."
        ),
        "rackpull" to Guide(
            es = "Coloca la barra en los soportes del rack a la altura de las rodillas.\n" +
                "Agárrala como en peso muerto, espalda recta, y estira la cadera hasta quedar erguido.\n" +
                "Baja controlado hasta apoyar la barra de nuevo en los soportes.",
            en = "Set the bar on the rack pins at about knee height.\n" +
                "Grip it like a deadlift, back flat, and drive your hips through to stand tall.\n" +
                "Lower under control until the bar rests back on the pins.",
            tipEs = "Es un peso muerto parcial: permite más carga, pero la espalda recta sigue siendo la regla.",
            tipEn = "It's a partial deadlift: more load is possible, but a flat back is still the rule."
        ),
        "invrow" to Guide(
            es = "Coloca una barra baja en el rack y cuélgate debajo con el cuerpo recto y los talones en el suelo.\n" +
                "Tira del pecho hacia la barra juntando los omóplatos.\n" +
                "Baja despacio hasta estirar los brazos sin dejar caer la cadera.",
            en = "Set a low bar in the rack and hang underneath with a straight body, heels on the floor.\n" +
                "Pull your chest to the bar, squeezing your shoulder blades.\n" +
                "Lower slowly to straight arms without letting your hips sag.",
            tipEs = "Mientras más horizontal el cuerpo, más difícil: sube la barra para hacerlo más fácil.",
            tipEn = "The more horizontal your body, the harder it is: raise the bar to make it easier."
        ),
        "pendlayrow" to Guide(
            es = "Con la barra en el suelo, inclina el tronco hasta quedar paralelo al suelo, espalda recta.\n" +
                "Tira de la barra explosiva hasta tocar la parte baja del pecho.\n" +
                "Devuélvela al suelo y repite desde parado total.",
            en = "With the bar on the floor, hinge until your torso is parallel to the ground, back flat.\n" +
                "Row the bar explosively to your lower chest.\n" +
                "Return it to the floor and repeat from a dead stop.",
            tipEs = "Cada repetición empieza con la barra quieta en el suelo: sin rebotes.",
            tipEn = "Every rep starts with the bar dead on the floor: no bouncing."
        ),
        "chestrow" to Guide(
            es = "Túmbate boca abajo en un banco inclinado con una mancuerna en cada mano.\n" +
                "Rema llevando los codos atrás y juntando los omóplatos.\n" +
                "Baja despacio hasta estirar los brazos.",
            en = "Lie chest-down on an incline bench with a dumbbell in each hand.\n" +
                "Row by driving your elbows back and squeezing your shoulder blades.\n" +
                "Lower slowly until your arms are straight.",
            tipEs = "El banco elimina el impulso: aquí no hay trampa posible, elige el peso con humildad.",
            tipEn = "The bench removes momentum: there's no cheating here, so pick the weight humbly."
        ),
        "sealrow" to Guide(
            es = "Túmbate boca abajo en un banco elevado con la barra o mancuernas colgando abajo.\n" +
                "Rema hasta tocar el banco por debajo, juntando los omóplatos.\n" +
                "Baja despacio hasta estirar del todo los brazos.",
            en = "Lie face-down on an elevated bench with the bar or dumbbells hanging below.\n" +
                "Row until you touch the underside of the bench, squeezing your shoulder blades.\n" +
                "Lower slowly to fully straight arms.",
            tipEs = "Todo el cuerpo descansa en el banco: es espalda pura, sin piernas ni impulso.",
            tipEn = "Your whole body rests on the bench: pure back work, no legs, no momentum."
        ),
        "meadowsrow" to Guide(
            es = "Ancla un extremo de la barra (landmine) y párate perpendicular a ella.\n" +
                "Agarra el extremo con una mano, tronco inclinado, y rema llevando el codo atrás.\n" +
                "Baja despacio hasta estirar el brazo y repite antes de cambiar de lado.",
            en = "Anchor one end of the bar (landmine) and stand perpendicular to it.\n" +
                "Grip the end with one hand, torso hinged, and row your elbow back.\n" +
                "Lower slowly to a straight arm; finish the set, then switch sides.",
            tipEs = "Apoya la mano libre en la rodilla para mantener la espalda estable.",
            tipEn = "Brace your free hand on your knee to keep your back stable."
        ),
        "closegrippulldown" to Guide(
            es = "Coloca el agarre estrecho (triángulo) en la polea alta y siéntate con los muslos sujetos.\n" +
                "Tira del agarre hasta la parte alta del pecho con los codos pegados al cuerpo.\n" +
                "Deja subir despacio hasta estirar los brazos.",
            en = "Attach the close-grip (V) handle to the high pulley and sit with your thighs secured.\n" +
                "Pull the handle to your upper chest, elbows close to your body.\n" +
                "Let it rise slowly until your arms are straight.",
            tipEs = "Saca pecho al tirar: la barra viene hacia ti, no tú hacia la barra.",
            tipEn = "Chest up as you pull: the handle comes to you, not you to the handle."
        ),
        "trapbardeadlift" to Guide(
            es = "Párate dentro de la barra hexagonal con los pies al ancho de cadera.\n" +
                "Agáchate, agarra las asas y levántate empujando el suelo con las piernas, espalda recta.\n" +
                "Baja controlado flexionando cadera y rodillas hasta apoyar el peso.",
            en = "Stand inside the trap bar with your feet hip-width apart.\n" +
                "Squat down, grip the handles and stand up by pushing the floor away, back flat.\n" +
                "Lower under control by bending hips and knees until the weight touches down.",
            tipEs = "Es la versión más amigable del peso muerto para empezar: el peso queda alineado contigo.",
            tipEn = "It's the friendliest deadlift variation to start with: the load stays in line with you."
        ),
        "machinepullover" to Guide(
            es = "Ajusta el asiento y sujeta la barra o los codos según el diseño de la máquina.\n" +
                "Lleva el peso en arco desde arriba hasta el abdomen con los brazos firmes.\n" +
                "Regresa despacio hasta sentir el estiramiento en los dorsales.",
            en = "Adjust the seat and grip the bar or rest your elbows depending on the machine's design.\n" +
                "Sweep the load in an arc from overhead down to your midsection, arms firm.\n" +
                "Return slowly until you feel a stretch in your lats.",
            tipEs = "Trabajas el dorsal sin cansar los brazos: concéntrate en tirar con las axilas.",
            tipEn = "It hits the lats without tiring your arms: focus on pulling from the armpits."
        ),
        "renegaderow" to Guide(
            es = "Ponte en posición de plancha alta con una mancuerna bajo cada mano.\n" +
                "Rema una mancuerna hasta la cadera manteniendo la cadera inmóvil.\n" +
                "Apóyala y rema con el otro brazo, alternando con control.",
            en = "Get into a high plank with a dumbbell under each hand.\n" +
                "Row one dumbbell to your hip while keeping your hips completely still.\n" +
                "Set it down and row with the other arm, alternating with control.",
            tipEs = "Separa más los pies para no rotar la cadera; usa mancuernas hexagonales que no rueden.",
            tipEn = "Widen your feet to stop your hips rotating; use hex dumbbells that won't roll."
        ),
        // ── Piernas ──
        "squat" to Guide(
            es = "Apoya la barra sobre los trapecios (no el cuello) y saca los pies al ancho de hombros.\n" +
                "Baja doblando cadera y rodillas, como sentándote, hasta que los muslos queden paralelos al suelo.\n" +
                "Empuja el suelo con toda la planta para subir, con el pecho arriba.",
            en = "Rest the bar on your traps (not your neck) and set your feet shoulder-width apart.\n" +
                "Sit down and back, bending hips and knees, until your thighs are parallel to the floor.\n" +
                "Drive through your whole foot to stand up, chest up.",
            tipEs = "Rodillas apuntando en la misma dirección que los pies y talones siempre pegados al suelo.",
            tipEn = "Knees track in line with your toes and heels stay glued to the floor."
        ),
        "frontsquat" to Guide(
            es = "Apoya la barra sobre los deltoides delanteros, con los codos altos apuntando al frente.\n" +
                "Baja recto doblando rodillas y cadera, manteniendo el tronco muy vertical.\n" +
                "Empuja el suelo para subir sin dejar caer los codos.",
            en = "Rest the bar on your front delts with your elbows high, pointing forward.\n" +
                "Squat straight down, keeping your torso very upright.\n" +
                "Drive up through the floor without letting your elbows drop.",
            tipEs = "Si los codos bajan, la barra se cae: la clave del ejercicio es mantenerlos arriba.",
            tipEn = "If your elbows drop, the bar rolls off: keeping them high is the whole trick."
        ),
        "smithsquat" to Guide(
            es = "Coloca los pies un poco por delante de la barra guiada, al ancho de hombros.\n" +
                "Gira la barra para desbloquearla y baja hasta muslos paralelos.\n" +
                "Empuja para subir y engancha la barra al terminar.",
            en = "Place your feet slightly in front of the guided bar, shoulder-width apart.\n" +
                "Rotate the bar to unhook it and squat until your thighs are parallel.\n" +
                "Drive up, and re-hook the bar when you finish.",
            tipEs = "Adelantar los pies te deja \"recostarte\" en la barra: es lo normal en Smith, no es trampa.",
            tipEn = "Feet forward lets you lean into the bar: that's normal on a Smith machine, not cheating."
        ),
        "hacksquat" to Guide(
            es = "Apoya la espalda y los hombros en los cojines, pies al ancho de hombros en la plataforma.\n" +
                "Suelta los seguros y baja hasta que las rodillas formen unos 90 grados.\n" +
                "Empuja la plataforma hasta casi estirar las piernas.",
            en = "Set your back and shoulders against the pads, feet shoulder-width on the platform.\n" +
                "Release the safeties and lower until your knees reach about 90 degrees.\n" +
                "Push the platform back up until your legs are almost straight.",
            tipEs = "La espalda no se despega del respaldo en ningún momento de la bajada.",
            tipEn = "Your back never leaves the pad at any point on the way down."
        ),
        "legpress" to Guide(
            es = "Siéntate con la espalda y la cadera bien pegadas al respaldo, pies al centro de la plataforma.\n" +
                "Baja el peso doblando las rodillas hacia el pecho hasta unos 90 grados.\n" +
                "Empuja con toda la planta hasta casi estirar las piernas, sin bloquear las rodillas.",
            en = "Sit with your back and hips firmly against the pad, feet mid-platform.\n" +
                "Lower the weight by bending your knees toward your chest to about 90 degrees.\n" +
                "Press through your whole foot until your legs are almost straight, without locking your knees.",
            tipEs = "Si la cadera se despega del respaldo al bajar, estás bajando de más: acorta el recorrido.",
            tipEn = "If your hips lift off the pad on the way down, you're going too deep: shorten the range."
        ),
        "bulgarian" to Guide(
            es = "Apoya el empeine de un pie en un banco detrás de ti y da un paso largo con el otro.\n" +
                "Baja vertical hasta que el muslo delantero quede paralelo al suelo.\n" +
                "Empuja con el talón delantero para subir; termina la serie y cambia de pierna.",
            en = "Rest the top of one foot on a bench behind you and step out with the other leg.\n" +
                "Lower straight down until your front thigh is parallel to the floor.\n" +
                "Drive through your front heel to rise; finish the set, then switch legs.",
            tipEs = "Si la rodilla delantera pasa mucho la punta del pie, aléjate un paso más del banco.",
            tipEn = "If your front knee shoots far past your toes, step a bit further from the bench."
        ),
        "lunge" to Guide(
            es = "De pie con una mancuerna en cada mano, da un paso largo al frente.\n" +
                "Baja hasta que la rodilla trasera casi toque el suelo, tronco erguido.\n" +
                "Empuja con la pierna delantera para volver y alterna las piernas.",
            en = "Standing with a dumbbell in each hand, take a long step forward.\n" +
                "Lower until your back knee almost touches the floor, torso upright.\n" +
                "Push off the front leg to return, then alternate legs.",
            tipEs = "Pasos largos trabajan más el glúteo; pasos cortos, más el cuádriceps.",
            tipEn = "Long steps hit the glutes more; short steps hit the quads more."
        ),
        "legext" to Guide(
            es = "Ajusta el asiento para que las rodillas queden alineadas con el eje de la máquina, espinillas tras el rodillo.\n" +
                "Extiende las piernas hasta casi estirarlas por completo.\n" +
                "Baja despacio sin dejar que las placas choquen.",
            en = "Adjust the seat so your knees line up with the machine's pivot, shins behind the pad.\n" +
                "Extend your legs until they're almost fully straight.\n" +
                "Lower slowly without letting the plates slam.",
            tipEs = "La bajada lenta es donde más crece el cuádriceps: no la regales.",
            tipEn = "The slow lowering is where the quads grow most: don't throw it away."
        ),
        "legcurl" to Guide(
            es = "Túmbate boca abajo con el rodillo justo por encima de los talones.\n" +
                "Flexiona las rodillas llevando los talones hacia el glúteo.\n" +
                "Baja despacio hasta estirar las piernas.",
            en = "Lie face-down with the pad just above your heels.\n" +
                "Curl your heels toward your glutes.\n" +
                "Lower slowly until your legs are straight.",
            tipEs = "Mantén la cadera pegada al banco: si se levanta, estás usando la espalda baja.",
            tipEn = "Keep your hips on the bench: if they rise, your lower back is doing the work."
        ),
        "rdl" to Guide(
            es = "De pie con la barra pegada a los muslos y las rodillas un poco flexionadas.\n" +
                "Empuja la cadera hacia atrás bajando la barra pegada a las piernas, espalda recta.\n" +
                "Cuando sientas el tirón en los femorales, aprieta el glúteo y vuelve a subir.",
            en = "Stand with the bar against your thighs, knees slightly bent.\n" +
                "Push your hips back, sliding the bar down your legs with a flat back.\n" +
                "When you feel the hamstring stretch, squeeze your glutes and stand back up.",
            tipEs = "Es una bisagra de cadera, no una sentadilla: las rodillas casi no se doblan.",
            tipEn = "It's a hip hinge, not a squat: the knees barely bend."
        ),
        "calf" to Guide(
            es = "De pie con las puntas de los pies en un escalón o disco y los talones en el aire.\n" +
                "Sube los talones lo más alto posible y aguanta un segundo arriba.\n" +
                "Baja despacio hasta sentir el estiramiento en la pantorrilla.",
            en = "Stand with the balls of your feet on a step or plate, heels hanging off.\n" +
                "Rise as high as you can on your toes and hold for a second.\n" +
                "Lower slowly until you feel a stretch in your calves.",
            tipEs = "Pausa arriba y estiramiento abajo: rebotar rápido no cuenta como repetición.",
            tipEn = "Pause at the top and stretch at the bottom: fast bouncing doesn't count as a rep."
        ),
        "seatedcalf" to Guide(
            es = "Siéntate con las rodillas bajo los cojines y las puntas de los pies en la plataforma.\n" +
                "Sube los talones lo más alto posible apretando la pantorrilla.\n" +
                "Baja despacio hasta estirar bien abajo.",
            en = "Sit with your knees under the pads and the balls of your feet on the platform.\n" +
                "Raise your heels as high as possible, squeezing your calves.\n" +
                "Lower slowly into a deep stretch.",
            tipEs = "Sentado trabaja el sóleo, el músculo profundo: complementa a las elevaciones de pie.",
            tipEn = "Seated raises hit the soleus, the deep muscle: they complement standing raises."
        ),
        "sumodeadlift" to Guide(
            es = "Postura bien ancha con las puntas de los pies hacia afuera y la barra sobre el medio del pie.\n" +
                "Agarra la barra con las manos por dentro de las piernas, espalda recta.\n" +
                "Empuja el suelo separando las rodillas y estira la cadera hasta quedar erguido.",
            en = "Take a wide stance with toes pointed out, bar over mid-foot.\n" +
                "Grip the bar with your hands inside your legs, back flat.\n" +
                "Push the floor apart with your feet and drive your hips through to stand tall.",
            tipEs = "Las rodillas empujan hacia afuera todo el tiempo, siguiendo la dirección de los pies.",
            tipEn = "Knees push outward the whole time, following the direction of your toes."
        ),
        "gobletsquat" to Guide(
            es = "Sujeta una mancuerna en vertical contra el pecho con ambas manos.\n" +
                "Baja en sentadilla profunda manteniendo el tronco erguido.\n" +
                "Empuja el suelo para subir con los talones firmes.",
            en = "Hold a dumbbell vertically against your chest with both hands.\n" +
                "Squat down deep, keeping your torso upright.\n" +
                "Drive through the floor to stand, heels planted.",
            tipEs = "Es la mejor sentadilla para aprender: el peso al frente te endereza solo.",
            tipEn = "It's the best squat to learn with: the front load straightens you up automatically."
        ),
        "stepup" to Guide(
            es = "Ponte frente a un cajón o banco firme y apoya un pie completo encima.\n" +
                "Sube empujando con el talón de la pierna de arriba, sin impulsarte con la de abajo.\n" +
                "Baja controlado y repite; termina la serie y cambia de pierna.",
            en = "Stand in front of a sturdy box or bench and place one whole foot on top.\n" +
                "Step up by driving through the top heel, without pushing off the bottom leg.\n" +
                "Lower under control and repeat; finish the set, then switch legs.",
            tipEs = "El truco: la pierna de abajo no empuja, solo acompaña. Si no sale, baja la altura del cajón.",
            tipEn = "The trick: the bottom leg doesn't push, it just follows. If you can't, use a lower box."
        ),
        "goodmorning" to Guide(
            es = "Con la barra sobre los trapecios y las rodillas un poco flexionadas.\n" +
                "Empuja la cadera atrás inclinando el tronco al frente con la espalda recta.\n" +
                "Cuando sientas el tirón en los femorales, vuelve a la vertical apretando el glúteo.",
            en = "With the bar on your traps and knees slightly bent.\n" +
                "Push your hips back, hinging your torso forward with a flat back.\n" +
                "When you feel the hamstring stretch, return upright by squeezing your glutes.",
            tipEs = "Peso ligero SIEMPRE en este ejercicio: la técnica manda, no la carga.",
            tipEn = "ALWAYS go light on this one: technique rules, not load."
        ),
        "walkinglunge" to Guide(
            es = "Da un paso largo al frente y baja hasta que la rodilla trasera casi toque el suelo.\n" +
                "Empuja con la pierna delantera y trae la trasera directamente a un nuevo paso.\n" +
                "Avanza alternando piernas con el tronco erguido.",
            en = "Take a long step forward and lower until your back knee nearly touches the floor.\n" +
                "Push off the front leg and bring the back leg straight into the next step.\n" +
                "Keep walking, alternating legs with your torso upright.",
            tipEs = "Pasos firmes y sin prisa: el equilibrio mejora solo con la práctica.",
            tipEn = "Steady, unhurried steps: balance improves with practice on its own."
        ),
        "presscalf" to Guide(
            es = "En la prensa, coloca solo las puntas de los pies en el borde inferior de la plataforma.\n" +
                "Empuja la plataforma con las puntas extendiendo los tobillos al máximo.\n" +
                "Regresa despacio hasta sentir el estiramiento en las pantorrillas.",
            en = "On the leg press, place just the balls of your feet on the platform's lower edge.\n" +
                "Push the platform by fully extending your ankles.\n" +
                "Return slowly until you feel a calf stretch.",
            tipEs = "Las piernas se quedan casi estiradas y quietas: solo se mueven los tobillos.",
            tipEn = "Legs stay nearly straight and still: only the ankles move."
        ),
        "nordiccurl" to Guide(
            es = "De rodillas sobre algo blando, con los tobillos bien sujetos por un compañero o soporte.\n" +
                "Déjate caer al frente lo más lento que puedas, frenando con los femorales.\n" +
                "Amortigua con las manos y ayúdate con un empujoncito para volver.",
            en = "Kneel on padding with your ankles anchored by a partner or support.\n" +
                "Fall forward as slowly as you can, braking with your hamstrings.\n" +
                "Catch yourself with your hands and push off lightly to return.",
            tipEs = "Es durísimo: al principio solo intenta frenar la caída. Eso ya es el ejercicio.",
            tipEn = "It's brutally hard: at first, just try to slow the fall. That IS the exercise."
        ),
        "sledpush" to Guide(
            es = "Agarra las barras del trineo con los brazos firmes y el tronco inclinado al frente.\n" +
                "Empuja con pasos cortos y potentes, extendiendo bien cada pierna.\n" +
                "Mantén la espalda recta y el abdomen apretado todo el trayecto.",
            en = "Grip the sled poles with firm arms and your torso leaning forward.\n" +
                "Drive with short, powerful steps, fully extending each leg.\n" +
                "Keep your back flat and core braced the whole way.",
            tipEs = "Si el trineo no avanza, quita peso: mejor rápido y fluido que atascado.",
            tipEn = "If the sled won't move, drop weight: fast and smooth beats stuck."
        ),
        "boxsquat" to Guide(
            es = "Coloca un cajón detrás de ti y haz la sentadilla hasta sentarte por completo.\n" +
                "Haz una pausa breve sin relajarte del todo, con la espalda recta.\n" +
                "Empuja el suelo para levantarte sin balancearte.",
            en = "Set a box behind you and squat until you sit fully on it.\n" +
                "Pause briefly without fully relaxing, back flat.\n" +
                "Drive through the floor to stand without rocking forward.",
            tipEs = "El cajón te enseña la profundidad correcta: siéntate, no te dejes caer.",
            tipEn = "The box teaches you proper depth: sit down, don't drop down."
        ),
        "pistolsquat" to Guide(
            es = "De pie a una pierna, con la otra extendida al frente y los brazos de contrapeso.\n" +
                "Baja lo más profundo que controles manteniendo el talón en el suelo.\n" +
                "Empuja para subir sin apoyar la pierna libre.",
            en = "Stand on one leg with the other extended forward, arms as counterweight.\n" +
                "Lower as deep as you can control, heel flat on the floor.\n" +
                "Drive back up without touching down the free leg.",
            tipEs = "Empieza sujetándote de un TRX, marco o puerta: nadie la saca libre el primer día.",
            tipEn = "Start holding a TRX, rack or doorway: nobody gets it freestanding on day one."
        ),
        "sissysquat" to Guide(
            es = "De pie con los talones elevados, sujétate de algo estable con una mano.\n" +
                "Deja que las rodillas viajen al frente mientras el tronco se inclina atrás, en una línea recta rodilla-hombro.\n" +
                "Baja lo que controles y vuelve apretando el cuádriceps.",
            en = "Stand with your heels raised, holding something stable with one hand.\n" +
                "Let your knees travel forward as your torso leans back, knees to shoulders in one line.\n" +
                "Lower as far as you control, then return by squeezing your quads.",
            tipEs = "Poco rango al principio: es un estiramiento brutal del cuádriceps bajo carga.",
            tipEn = "Small range at first: it's a brutal loaded quad stretch."
        ),
        "beltsquat" to Guide(
            es = "Ponte el cinturón de la máquina en la cadera y súbete a la plataforma.\n" +
                "Baja en sentadilla con el tronco erguido: el peso cuelga de la cadera.\n" +
                "Empuja el suelo para subir hasta estirar las piernas.",
            en = "Attach the machine's belt around your hips and step onto the platform.\n" +
                "Squat down with an upright torso: the load hangs from your hips.\n" +
                "Drive through the floor until your legs are straight.",
            tipEs = "Ideal si la barra te molesta la espalda: mismas piernas, cero carga en la columna.",
            tipEn = "Great if the bar bothers your back: same leg work, zero spinal load."
        ),
        "seatedlegcurl" to Guide(
            es = "Siéntate con el rodillo detrás de los tobillos y el cojín sobre los muslos.\n" +
                "Flexiona las rodillas llevando los talones hacia abajo y atrás.\n" +
                "Regresa despacio hasta estirar las piernas.",
            en = "Sit with the pad behind your ankles and the thigh pad locked over your legs.\n" +
                "Curl your heels down and back by bending your knees.\n" +
                "Return slowly until your legs are straight.",
            tipEs = "Agárrate de las asas y pega la espalda al respaldo para no hacer trampa con la cadera.",
            tipEn = "Hold the handles and keep your back on the pad so your hips can't cheat."
        ),
        "stiffdeadlift" to Guide(
            es = "De pie con la barra pegada a los muslos y las piernas casi rectas.\n" +
                "Baja la barra pegada a las piernas empujando la cadera atrás, espalda recta.\n" +
                "Baja hasta donde llegues sin redondear la espalda y sube apretando el glúteo.",
            en = "Stand with the bar against your thighs, legs nearly straight.\n" +
                "Lower the bar down your legs by pushing your hips back, back flat.\n" +
                "Go as low as you can without rounding, then rise by squeezing your glutes.",
            tipEs = "La profundidad la marca tu flexibilidad, no el suelo: para donde la espalda se mantenga recta.",
            tipEn = "Depth is set by your flexibility, not the floor: stop where your back stays flat."
        ),
        "singlelegrdl" to Guide(
            es = "De pie sobre una pierna con una mancuerna en la mano contraria.\n" +
                "Inclina el tronco al frente mientras la pierna libre sube atrás como contrapeso.\n" +
                "Baja hasta sentir el femoral y vuelve apretando el glúteo de apoyo.",
            en = "Stand on one leg with a dumbbell in the opposite hand.\n" +
                "Hinge your torso forward as your free leg rises behind you as a counterweight.\n" +
                "Lower until you feel the hamstring, then rise by squeezing the standing glute.",
            tipEs = "Cadera cuadrada mirando al suelo: si se abre hacia un lado, pierdes el ejercicio.",
            tipEn = "Keep your hips square to the floor: if one side opens up, you lose the exercise."
        ),
        "reverselunge" to Guide(
            es = "De pie, da un paso largo hacia atrás con una pierna.\n" +
                "Baja hasta que la rodilla trasera casi toque el suelo, tronco erguido.\n" +
                "Empuja con el talón delantero para volver a juntar los pies.",
            en = "From standing, take a long step backward with one leg.\n" +
                "Lower until your back knee almost touches the floor, torso upright.\n" +
                "Drive through your front heel to bring your feet back together.",
            tipEs = "Más amable con las rodillas que la zancada al frente: perfecta para empezar.",
            tipEn = "Kinder to the knees than forward lunges: perfect for starting out."
        ),
        "donkeycalf" to Guide(
            es = "Inclina el tronco al frente apoyando los antebrazos en un soporte, cadera flexionada.\n" +
                "Con las puntas de los pies en el borde, sube los talones al máximo.\n" +
                "Baja despacio hasta el estiramiento completo.",
            en = "Hinge forward, resting your forearms on a support, hips bent.\n" +
                "With the balls of your feet on the edge, raise your heels as high as possible.\n" +
                "Lower slowly into a full stretch.",
            tipEs = "La cadera flexionada estira más el gemelo: sentirás más que de pie con el mismo peso.",
            tipEn = "The bent hips pre-stretch the calf: it feels harder than standing with the same weight."
        ),
        "wallsit" to Guide(
            es = "Apoya toda la espalda en la pared y baja hasta que los muslos queden paralelos al suelo.\n" +
                "Rodillas a 90 grados, justo sobre los tobillos, y manos fuera de las piernas.\n" +
                "Aguanta la posición respirando normal hasta completar el tiempo.",
            en = "Press your whole back against the wall and slide down until your thighs are parallel to the floor.\n" +
                "Knees at 90 degrees, right above your ankles, hands off your legs.\n" +
                "Hold the position, breathing normally, until time is up.",
            tipEs = "Apoyar las manos en los muslos es trampa: déjalas colgando o cruzadas al pecho.",
            tipEn = "Resting your hands on your thighs is cheating: let them hang or cross your chest."
        ),
        "jumpsquat" to Guide(
            es = "Pies al ancho de hombros, baja a media sentadilla con los brazos atrás.\n" +
                "Salta explosivo hacia arriba estirando todo el cuerpo.\n" +
                "Aterriza suave con las rodillas flexionadas y enlaza la siguiente.",
            en = "Feet shoulder-width, drop into a half squat with your arms back.\n" +
                "Jump explosively upward, fully extending your body.\n" +
                "Land softly with bent knees and flow into the next rep.",
            tipEs = "Aterriza como un gato, sin ruido: si el aterrizaje suena fuerte, está mal hecho.",
            tipEn = "Land like a cat, silently: if the landing is loud, it's wrong."
        ),
        // ── Glúteos ──
        "hipthrust" to Guide(
            es = "Apoya la espalda alta en un banco firme, con la barra acolchada sobre la cadera.\n" +
                "Empuja con los talones y sube la cadera hasta que el tronco quede horizontal.\n" +
                "Aprieta fuerte el glúteo un segundo arriba y baja controlado.",
            en = "Rest your upper back on a sturdy bench with the padded bar over your hips.\n" +
                "Drive through your heels and raise your hips until your torso is horizontal.\n" +
                "Squeeze your glutes hard for a second at the top, then lower under control.",
            tipEs = "Barbilla al pecho y mirada al frente: si miras al techo, arqueas la lumbar.",
            tipEn = "Chin tucked, eyes forward: looking at the ceiling arches your lower back."
        ),
        "kickback" to Guide(
            es = "Ponte la tobillera de la polea baja y apóyate en la máquina con las manos.\n" +
                "Lleva la pierna atrás y arriba con la rodilla casi recta, apretando el glúteo.\n" +
                "Regresa despacio sin que la placa descanse entre repeticiones.",
            en = "Strap the ankle cuff to the low pulley and brace your hands on the machine.\n" +
                "Kick your leg back and up with a nearly straight knee, squeezing the glute.\n" +
                "Return slowly without letting the stack rest between reps.",
            tipEs = "Patada corta y apretada: si arqueas la espalda para subir más, ya no trabaja el glúteo.",
            tipEn = "Short, tight kicks: arching your back for extra height takes the glute out of it."
        ),
        "abduction" to Guide(
            es = "Siéntate en la máquina con las rodillas contra los cojines laterales.\n" +
                "Abre las piernas contra la resistencia lo más que puedas.\n" +
                "Cierra despacio sin dejar que las placas choquen.",
            en = "Sit in the machine with your knees against the side pads.\n" +
                "Push your legs apart against the resistance as far as you can.\n" +
                "Close slowly without letting the plates slam.",
            tipEs = "Inclinar el tronco un poco al frente activa más el glúteo medio.",
            tipEn = "Leaning your torso slightly forward hits the glute medius harder."
        ),
        "adduction" to Guide(
            es = "Siéntate en la máquina con la cara interna de las rodillas contra los cojines.\n" +
                "Junta las piernas apretando los aductores.\n" +
                "Abre despacio hasta un estiramiento cómodo.",
            en = "Sit in the machine with the inside of your knees against the pads.\n" +
                "Squeeze your legs together using your inner thighs.\n" +
                "Open slowly to a comfortable stretch.",
            tipEs = "Ajusta el rango inicial a tu flexibilidad: se progresa abriendo poco a poco.",
            tipEn = "Set the starting range to your flexibility: progress by opening it gradually."
        ),
        "glutebridge" to Guide(
            es = "Túmbate boca arriba con las rodillas flexionadas y los pies cerca del glúteo.\n" +
                "Empuja con los talones y sube la cadera apretando el glúteo.\n" +
                "Aguanta un segundo arriba y baja despacio.",
            en = "Lie on your back with knees bent and feet close to your glutes.\n" +
                "Drive through your heels and lift your hips, squeezing your glutes.\n" +
                "Hold for a second at the top, then lower slowly.",
            tipEs = "Arriba debes formar una línea recta de rodillas a hombros, sin arquear la lumbar.",
            tipEn = "At the top you should form a straight line from knees to shoulders, without arching your lower back."
        ),
        "kickbackmachine" to Guide(
            es = "Apóyate en la máquina y coloca un pie en el pedal o plataforma.\n" +
                "Empuja el pedal atrás y arriba extendiendo la cadera, apretando el glúteo.\n" +
                "Regresa despacio y completa la serie antes de cambiar de pierna.",
            en = "Brace on the machine and place one foot on the pedal or platform.\n" +
                "Drive the pedal back and up by extending your hip, squeezing the glute.\n" +
                "Return slowly and finish the set before switching legs.",
            tipEs = "El tronco queda quieto: solo se mueve la pierna, sin balancear la espalda.",
            tipEn = "Torso stays still: only the leg moves, no rocking your back."
        ),
        "sumosquat" to Guide(
            es = "Postura bien ancha con las puntas hacia afuera y una mancuerna colgando entre las piernas.\n" +
                "Baja con el tronco erguido hasta que los muslos queden paralelos.\n" +
                "Empuja el suelo separando las rodillas para subir.",
            en = "Take a wide stance, toes out, with a dumbbell hanging between your legs.\n" +
                "Squat with an upright torso until your thighs are parallel.\n" +
                "Drive up, pushing your knees outward.",
            tipEs = "Rodillas siempre hacia afuera, en la dirección de los pies: nunca se juntan al subir.",
            tipEn = "Knees always track outward over your toes: never cave in on the way up."
        ),
        "pullthrough" to Guide(
            es = "De espaldas a la polea baja, agarra la cuerda entre las piernas y da dos pasos al frente.\n" +
                "Empuja la cadera atrás dejando que la cuerda pase entre las piernas, espalda recta.\n" +
                "Vuelve a la vertical apretando el glúteo, sin tirar con los brazos.",
            en = "Facing away from the low pulley, grab the rope between your legs and step forward.\n" +
                "Push your hips back, letting the rope travel between your legs, back flat.\n" +
                "Return upright by squeezing your glutes, not pulling with your arms.",
            tipEs = "Los brazos son solo ganchos: todo el movimiento nace de la cadera.",
            tipEn = "Your arms are just hooks: the whole movement comes from the hips."
        ),
        "frogpump" to Guide(
            es = "Túmbate boca arriba, junta las plantas de los pies y deja caer las rodillas a los lados.\n" +
                "Empuja con el borde externo de los pies y sube la cadera.\n" +
                "Aprieta el glúteo arriba y baja controlado a ritmo continuo.",
            en = "Lie on your back, press the soles of your feet together and let your knees fall out.\n" +
                "Drive through the outer edges of your feet and lift your hips.\n" +
                "Squeeze your glutes at the top and lower in a steady rhythm.",
            tipEs = "Es de reps altas (15–30): busca el ardor del glúteo, no el peso.",
            tipEn = "It's a high-rep move (15–30): chase the glute burn, not the load."
        ),
        "singlehipthrust" to Guide(
            es = "Espalda alta apoyada en el banco, un pie en el suelo y la otra pierna elevada.\n" +
                "Empuja con el talón de apoyo y sube la cadera hasta la línea horizontal.\n" +
                "Aprieta el glúteo arriba, baja despacio y cambia de pierna al terminar.",
            en = "Upper back on the bench, one foot planted and the other leg raised.\n" +
                "Drive through the planted heel and lift your hips to horizontal.\n" +
                "Squeeze at the top, lower slowly, and switch legs after the set.",
            tipEs = "La cadera sube recta y nivelada: que no se incline hacia el lado de la pierna libre.",
            tipEn = "Hips rise straight and level: don't let them tilt toward the free-leg side."
        ),
        "curtsylunge" to Guide(
            es = "De pie, cruza una pierna por detrás de la otra en diagonal, como una reverencia.\n" +
                "Baja hasta que la rodilla trasera casi toque el suelo, tronco erguido.\n" +
                "Empuja con el talón delantero para volver y alterna los lados.",
            en = "From standing, step one leg diagonally behind the other, like a curtsy.\n" +
                "Lower until your back knee nearly touches the floor, torso upright.\n" +
                "Drive through your front heel to return, alternating sides.",
            tipEs = "La rodilla delantera apunta siempre al frente aunque la pierna trasera cruce.",
            tipEn = "Your front knee keeps pointing forward even as the back leg crosses."
        ),
        "lateralwalk" to Guide(
            es = "Colócate una banda elástica justo por encima de las rodillas o en los tobillos.\n" +
                "Baja a semisentadilla y da pasos laterales manteniendo la tensión de la banda.\n" +
                "Recorre unos pasos en una dirección y regresa sin juntar del todo los pies.",
            en = "Place a resistance band just above your knees or around your ankles.\n" +
                "Drop into a quarter squat and step sideways, keeping band tension.\n" +
                "Walk a few steps one way, then back, never letting your feet fully touch.",
            tipEs = "Mantente abajo todo el recorrido: si te levantas entre pasos, se pierde la tensión.",
            tipEn = "Stay low the whole way: standing up between steps kills the tension."
        ),
        // ── Hombros ──
        "ohp" to Guide(
            es = "De pie con la barra apoyada en las clavículas y las manos justo por fuera de los hombros.\n" +
                "Empuja la barra en vertical hasta estirar los brazos sobre la cabeza.\n" +
                "Baja controlado hasta las clavículas, con las muñecas rectas.",
            en = "Stand with the bar resting on your collarbones, hands just outside your shoulders.\n" +
                "Press the bar straight up until your arms are locked overhead.\n" +
                "Lower under control back to your collarbones, wrists straight.",
            tipEs = "Aprieta glúteos y abdomen como una tabla: así no arqueas la espalda baja al empujar.",
            tipEn = "Squeeze your glutes and abs like a plank: that stops your lower back arching as you press."
        ),
        "seateddb" to Guide(
            es = "Siéntate con respaldo y lleva las mancuernas a la altura de las orejas, palmas al frente.\n" +
                "Empuja hacia arriba hasta casi juntarlas sobre la cabeza.\n" +
                "Baja despacio hasta la altura de las orejas.",
            en = "Sit with back support, dumbbells at ear height, palms facing forward.\n" +
                "Press up until the dumbbells nearly touch overhead.\n" +
                "Lower slowly back to ear height.",
            tipEs = "Impulsa las mancuernas con las rodillas para colocarlas: te ahorra el momento más difícil.",
            tipEn = "Kick the dumbbells up with your knees to get in position: it skips the hardest moment."
        ),
        "arnold" to Guide(
            es = "Sentado, empieza con las mancuernas frente a la cara y las palmas mirando hacia ti.\n" +
                "Mientras empujas hacia arriba, gira las muñecas hasta terminar con las palmas al frente.\n" +
                "Baja deshaciendo el giro hasta la posición inicial.",
            en = "Seated, start with the dumbbells in front of your face, palms facing you.\n" +
                "As you press up, rotate your wrists so you finish with palms facing forward.\n" +
                "Lower while reversing the rotation back to the start.",
            tipEs = "El giro debe ser suave y continuo durante todo el empuje, no un tirón al final.",
            tipEn = "The rotation should be smooth and continuous through the press, not a flick at the end."
        ),
        "machinesp" to Guide(
            es = "Ajusta el asiento para que las agarraderas queden a la altura de los hombros.\n" +
                "Empuja hacia arriba hasta casi estirar los brazos.\n" +
                "Baja despacio hasta la altura de los hombros sin soltar la tensión.",
            en = "Adjust the seat so the handles sit at shoulder height.\n" +
                "Press up until your arms are almost straight.\n" +
                "Lower slowly to shoulder height without losing tension.",
            tipEs = "Espalda pegada al respaldo: si te arqueas para empujar, el peso es excesivo.",
            tipEn = "Back flat against the pad: if you arch to press, the weight is too heavy."
        ),
        "lateral" to Guide(
            es = "De pie con una mancuerna a cada lado y los codos apenas flexionados.\n" +
                "Sube los brazos a los lados hasta la altura de los hombros, como sirviendo agua con los meñiques.\n" +
                "Baja despacio, resistiendo la caída.",
            en = "Stand with a dumbbell at each side, elbows slightly bent.\n" +
                "Raise your arms out to shoulder height, pinkies slightly up, like pouring water.\n" +
                "Lower slowly, resisting on the way down.",
            tipEs = "Peso ligero y cero impulso: si el tronco se balancea, el hombro deja de trabajar.",
            tipEn = "Light weight, zero swing: if your torso rocks, your delts stop doing the work."
        ),
        "cablelateral" to Guide(
            es = "De pie junto a la polea baja, toma el agarre con la mano del lado contrario.\n" +
                "Sube el brazo lateralmente hasta la altura del hombro, cruzando frente al cuerpo.\n" +
                "Baja despacio y completa la serie antes de cambiar de lado.",
            en = "Stand beside the low pulley and grab the handle with your far hand.\n" +
                "Raise your arm out to shoulder height, starting across your body.\n" +
                "Lower slowly and finish the set before switching sides.",
            tipEs = "La polea mantiene la tensión todo el recorrido: sentirás más que con mancuerna al mismo peso.",
            tipEn = "The cable keeps tension through the whole range: it feels harder than a dumbbell at the same weight."
        ),
        "frontraise" to Guide(
            es = "De pie con las mancuernas frente a los muslos, palmas hacia ti.\n" +
                "Sube los brazos al frente hasta la altura de los hombros.\n" +
                "Baja despacio sin balancear el tronco.",
            en = "Stand with the dumbbells in front of your thighs, palms facing you.\n" +
                "Raise your arms forward to shoulder height.\n" +
                "Lower slowly without rocking your torso.",
            tipEs = "Puedes alternar brazos para mantener mejor la postura y el control.",
            tipEn = "Alternating arms helps you keep better posture and control."
        ),
        "reversefly" to Guide(
            es = "Inclina el tronco al frente casi paralelo al suelo, mancuernas colgando y codos un poco flexionados.\n" +
                "Abre los brazos a los lados hasta la altura de los hombros, juntando los omóplatos.\n" +
                "Baja despacio por el mismo camino.",
            en = "Hinge your torso nearly parallel to the floor, dumbbells hanging, elbows slightly bent.\n" +
                "Raise your arms out to shoulder height, squeezing your shoulder blades.\n" +
                "Lower slowly along the same path.",
            tipEs = "Este músculo (hombro posterior) es débil en casi todos: empieza con muy poco peso.",
            tipEn = "The rear delts are weak in almost everyone: start very light."
        ),
        "facepull" to Guide(
            es = "Coloca la cuerda en la polea a la altura de la cara y agárrala con los pulgares hacia ti.\n" +
                "Tira de la cuerda hacia la cara separando los extremos, con los codos altos.\n" +
                "Termina con las manos junto a las orejas y regresa despacio.",
            en = "Set the rope at face height and grip it with your thumbs toward you.\n" +
                "Pull the rope toward your face, spreading the ends apart, elbows high.\n" +
                "Finish with your hands beside your ears, then return slowly.",
            tipEs = "Es el mejor amigo de tus hombros: peso ligero, técnica fina y muchas repeticiones.",
            tipEn = "It's your shoulders' best friend: light weight, clean form, high reps."
        ),
        "shrug" to Guide(
            es = "De pie con la barra colgando frente a los muslos, brazos estirados.\n" +
                "Encoge los hombros hacia las orejas lo más alto posible.\n" +
                "Aguanta un segundo arriba y baja despacio.",
            en = "Stand with the bar hanging in front of your thighs, arms straight.\n" +
                "Shrug your shoulders straight up toward your ears as high as possible.\n" +
                "Hold for a second at the top, then lower slowly.",
            tipEs = "Los hombros suben y bajan en línea recta: nada de girarlos en círculos.",
            tipEn = "Shoulders move straight up and down: no rolling in circles."
        ),
        "uprightrow" to Guide(
            es = "De pie con la barra frente a los muslos, agarre al ancho de los hombros.\n" +
                "Sube la barra pegada al cuerpo hasta la altura del pecho, codos hacia arriba.\n" +
                "Baja despacio por el mismo camino.",
            en = "Stand with the bar in front of your thighs, hands shoulder-width apart.\n" +
                "Pull the bar up close to your body to chest height, elbows leading.\n" +
                "Lower slowly along the same path.",
            tipEs = "No subas más allá del pecho y usa agarre amplio: si molesta el hombro, cambia a mancuernas.",
            tipEn = "Don't pull above chest height and keep the grip wide: if your shoulder complains, switch to dumbbells."
        ),
        "dbshrug" to Guide(
            es = "De pie con una mancuerna a cada lado del cuerpo, brazos estirados.\n" +
                "Encoge los hombros hacia las orejas lo más alto posible.\n" +
                "Aguanta arriba un segundo y baja despacio.",
            en = "Stand with a dumbbell at each side, arms straight.\n" +
                "Shrug your shoulders as high as possible toward your ears.\n" +
                "Hold at the top for a second, then lower slowly.",
            tipEs = "Con mancuernas los brazos cuelgan naturales a los lados: más cómodo que la barra.",
            tipEn = "With dumbbells your arms hang naturally at your sides: more comfortable than a bar."
        ),
        "landminepress" to Guide(
            es = "Ancla un extremo de la barra en la esquina o soporte landmine y toma el otro con una mano a la altura del hombro.\n" +
                "Empuja la barra al frente y arriba en diagonal hasta estirar el brazo.\n" +
                "Baja controlado y completa la serie antes de cambiar de brazo.",
            en = "Anchor one end of the bar in a landmine and hold the other at shoulder height with one hand.\n" +
                "Press the bar forward and up on a diagonal until your arm is straight.\n" +
                "Lower under control; finish the set, then switch arms.",
            tipEs = "El empuje diagonal es más amigable con el hombro que el press vertical estricto.",
            tipEn = "The diagonal path is friendlier to the shoulder than a strict vertical press."
        ),
        "lateralmachine" to Guide(
            es = "Siéntate con los brazos bajo los cojines laterales de la máquina.\n" +
                "Sube los codos a los lados hasta la altura de los hombros.\n" +
                "Baja despacio sin dejar que las placas descansen.",
            en = "Sit with your arms under the machine's side pads.\n" +
                "Raise your elbows out to shoulder height.\n" +
                "Lower slowly without letting the plates rest.",
            tipEs = "La máquina elimina el balanceo: perfecta para sentir el hombro sin trampas.",
            tipEn = "The machine removes all swinging: perfect for feeling the delts with no cheating."
        ),
        "reversepec" to Guide(
            es = "Siéntate mirando hacia el respaldo del pec deck, con las agarraderas al frente.\n" +
                "Abre los brazos hacia atrás en arco, juntando los omóplatos.\n" +
                "Regresa despacio sin soltar la tensión.",
            en = "Sit facing the pec deck's backrest with the handles in front of you.\n" +
                "Sweep your arms back in an arc, squeezing your shoulder blades.\n" +
                "Return slowly without losing tension.",
            tipEs = "Codos a la altura de los hombros durante todo el arco: no dejes que caigan.",
            tipEn = "Elbows stay at shoulder height through the whole arc: don't let them drop."
        ),
        "pushpress" to Guide(
            es = "Barra en las clavículas, como en el press militar.\n" +
                "Haz una mini flexión de rodillas y usa ese impulso para lanzar la barra arriba.\n" +
                "Bloquea los brazos sobre la cabeza y baja controlado.",
            en = "Bar on your collarbones, like an overhead press.\n" +
                "Dip slightly at the knees and use that drive to launch the bar up.\n" +
                "Lock out overhead, then lower under control.",
            tipEs = "El impulso de piernas permite más peso, pero la bajada sigue siendo lenta y controlada.",
            tipEn = "The leg drive allows more weight, but the lowering stays slow and controlled."
        ),
        "smithpress" to Guide(
            es = "Coloca un banco con respaldo bajo la barra guiada, agarraderas a la altura de los hombros.\n" +
                "Desbloquea la barra y empújala en vertical hasta estirar los brazos.\n" +
                "Baja despacio hasta la altura de la barbilla y repite.",
            en = "Place an upright bench under the guided bar, handles at shoulder height.\n" +
                "Unhook the bar and press it straight up to full arm extension.\n" +
                "Lower slowly to chin height and repeat.",
            tipEs = "Coloca el banco de modo que la barra baje justo frente a la cara, sin chocar con ella.",
            tipEn = "Position the bench so the bar travels just in front of your face without hitting it."
        ),
        "platefrontraise" to Guide(
            es = "Sujeta un disco con ambas manos a los lados, como un volante, frente a los muslos.\n" +
                "Sube el disco al frente hasta la altura de los ojos con los brazos casi rectos.\n" +
                "Baja despacio sin balancear el tronco.",
            en = "Hold a plate with both hands at its sides, like a steering wheel, in front of your thighs.\n" +
                "Raise the plate forward to eye height with nearly straight arms.\n" +
                "Lower slowly without rocking your torso.",
            tipEs = "Aprieta el abdomen para no arquear la lumbar cuando el disco sube.",
            tipEn = "Brace your abs so your lower back doesn't arch as the plate rises."
        ),
        "dbuprightrow" to Guide(
            es = "De pie con las mancuernas frente a los muslos, palmas hacia ti.\n" +
                "Súbelas pegadas al cuerpo hasta la altura del pecho, codos hacia arriba.\n" +
                "Baja despacio por el mismo camino.",
            en = "Stand with the dumbbells in front of your thighs, palms facing you.\n" +
                "Pull them up close to your body to chest height, elbows leading.\n" +
                "Lower slowly along the same path.",
            tipEs = "Las mancuernas dejan que las muñecas giren libres: más cómodo que la barra si algo molesta.",
            tipEn = "Dumbbells let your wrists rotate freely: more comfortable than a bar if anything hurts."
        ),
        "bandpullapart" to Guide(
            es = "Sujeta una banda elástica al frente con los brazos estirados a la altura de los hombros.\n" +
                "Sepárala llevando las manos a los lados hasta que la banda toque el pecho.\n" +
                "Regresa despacio manteniendo los brazos rectos.",
            en = "Hold a band in front of you with straight arms at shoulder height.\n" +
                "Pull it apart, bringing your hands out until the band touches your chest.\n" +
                "Return slowly, keeping your arms straight.",
            tipEs = "Ideal de calentamiento o entre series: hombros sanos con dos minutos al día.",
            tipEn = "Great as a warm-up or between sets: healthy shoulders in two minutes a day."
        ),
        "yraise" to Guide(
            es = "Inclina el tronco al frente con las mancuernas colgando, pulgares hacia arriba.\n" +
                "Sube los brazos en diagonal formando una Y con el cuerpo.\n" +
                "Baja despacio hasta la posición inicial.",
            en = "Hinge your torso forward with the dumbbells hanging, thumbs up.\n" +
                "Raise your arms diagonally to form a Y with your body.\n" +
                "Lower slowly back to the start.",
            tipEs = "Con muy poco peso alcanza: es un ejercicio de control, no de carga.",
            tipEn = "Very light weight is enough: it's a control exercise, not a load exercise."
        ),
        // ── Bíceps ──
        "bbcurl" to Guide(
            es = "De pie con la barra en las manos, palmas al frente y codos pegados al cuerpo.\n" +
                "Sube la barra hasta los hombros doblando solo los codos.\n" +
                "Baja despacio hasta estirar del todo los brazos.",
            en = "Stand holding the bar, palms forward, elbows pinned to your sides.\n" +
                "Curl the bar to your shoulders, bending only at the elbows.\n" +
                "Lower slowly until your arms are fully straight.",
            tipEs = "Si el cuerpo se balancea para subir la barra, el peso es demasiado: baja la carga.",
            tipEn = "If your body swings to lift the bar, it's too heavy: drop the weight."
        ),
        "dbcurl" to Guide(
            es = "De pie con una mancuerna en cada mano, palmas al frente y codos pegados.\n" +
                "Sube las mancuernas hasta los hombros sin mover los codos de sitio.\n" +
                "Baja despacio hasta estirar los brazos.",
            en = "Stand with a dumbbell in each hand, palms forward, elbows pinned.\n" +
                "Curl the dumbbells to your shoulders without your elbows drifting.\n" +
                "Lower slowly until your arms are straight.",
            tipEs = "Puedes alternar brazos: ayuda a concentrarte en hacer cada repetición limpia.",
            tipEn = "You can alternate arms: it helps you focus on making each rep clean."
        ),
        "hammer" to Guide(
            es = "De pie con las mancuernas a los lados y las palmas enfrentadas, como sujetando martillos.\n" +
                "Sube las mancuernas hasta los hombros manteniendo las palmas enfrentadas.\n" +
                "Baja despacio hasta estirar los brazos.",
            en = "Stand with the dumbbells at your sides, palms facing each other, like holding hammers.\n" +
                "Curl the dumbbells to your shoulders, keeping the palms facing in.\n" +
                "Lower slowly until your arms are straight.",
            tipEs = "Este agarre trabaja también el antebrazo: suele permitir algo más de peso que el curl normal.",
            tipEn = "This grip also works the forearm: it usually allows a bit more weight than regular curls."
        ),
        "inclinecurl" to Guide(
            es = "Siéntate en un banco inclinado a 45–60 grados y deja colgar los brazos atrás.\n" +
                "Sube las mancuernas doblando los codos sin adelantar los hombros.\n" +
                "Baja despacio hasta sentir el estiramiento del bíceps.",
            en = "Sit on a 45–60 degree incline bench and let your arms hang back.\n" +
                "Curl the dumbbells up without your shoulders rolling forward.\n" +
                "Lower slowly until you feel the biceps stretch.",
            tipEs = "Los brazos cuelgan por detrás del cuerpo: ese estiramiento extra es la gracia del ejercicio.",
            tipEn = "Your arms hang behind your body: that extra stretch is the whole point."
        ),
        "preacher" to Guide(
            es = "Apoya la parte trasera de los brazos en el cojín del banco predicador.\n" +
                "Sube la barra o mancuerna hasta arriba sin despegar los brazos del cojín.\n" +
                "Baja despacio hasta casi estirar los codos.",
            en = "Rest the back of your upper arms on the preacher bench pad.\n" +
                "Curl the bar or dumbbell up without your arms leaving the pad.\n" +
                "Lower slowly until your elbows are almost straight.",
            tipEs = "Cuidado abajo: no estires de golpe los codos con peso, frena los últimos centímetros.",
            tipEn = "Careful at the bottom: don't snap your elbows straight under load, brake the last inches."
        ),
        "cablecurl" to Guide(
            es = "De pie frente a la polea baja con la barra en las manos, codos pegados al cuerpo.\n" +
                "Sube la barra hasta los hombros doblando solo los codos.\n" +
                "Baja despacio manteniendo la tensión del cable.",
            en = "Stand facing the low pulley holding the bar, elbows pinned to your sides.\n" +
                "Curl the bar to your shoulders, bending only at the elbows.\n" +
                "Lower slowly, keeping tension on the cable.",
            tipEs = "El cable tensa incluso abajo del todo: por eso se siente más duro que la barra libre.",
            tipEn = "The cable stays tense even at the very bottom: that's why it feels harder than a free bar."
        ),
        "concentration" to Guide(
            es = "Sentado, apoya el codo contra la cara interna del muslo con la mancuerna colgando.\n" +
                "Sube la mancuerna hasta el hombro sin mover el codo del muslo.\n" +
                "Baja despacio hasta estirar el brazo y cambia al terminar la serie.",
            en = "Seated, brace your elbow against your inner thigh with the dumbbell hanging.\n" +
                "Curl the dumbbell to your shoulder without the elbow leaving your thigh.\n" +
                "Lower slowly to a straight arm; switch arms after the set.",
            tipEs = "Aquí no existe el impulso: elige un peso que puedas mover solo con el bíceps.",
            tipEn = "There's no momentum here: pick a weight your biceps can move alone."
        ),
        "ezcurl" to Guide(
            es = "Agarra la barra EZ en las curvas, con las muñecas ligeramente giradas hacia adentro.\n" +
                "Sube la barra hasta los hombros con los codos pegados al cuerpo.\n" +
                "Baja despacio hasta estirar los brazos.",
            en = "Grip the EZ bar on its angled bends, wrists slightly turned in.\n" +
                "Curl the bar to your shoulders with elbows pinned to your sides.\n" +
                "Lower slowly until your arms are straight.",
            tipEs = "Si el curl con barra recta te molesta las muñecas, esta es tu barra.",
            tipEn = "If straight-bar curls bother your wrists, this is your bar."
        ),
        "spidercurl" to Guide(
            es = "Túmbate boca abajo en un banco inclinado con los brazos colgando en vertical.\n" +
                "Sube las mancuernas hasta arriba sin mover los codos.\n" +
                "Baja despacio hasta estirar del todo.",
            en = "Lie chest-down on an incline bench with your arms hanging straight down.\n" +
                "Curl the dumbbells up without your elbows moving.\n" +
                "Lower slowly to a full stretch.",
            tipEs = "El pecho apoyado hace imposible el balanceo: repeticiones estrictas garantizadas.",
            tipEn = "The chest support makes swinging impossible: strict reps guaranteed."
        ),
        "cablehammer" to Guide(
            es = "Coloca la cuerda en la polea baja y agárrala con las palmas enfrentadas.\n" +
                "Sube la cuerda hasta los hombros con los codos pegados al cuerpo.\n" +
                "Baja despacio manteniendo la tensión.",
            en = "Attach the rope to the low pulley and grip it with palms facing each other.\n" +
                "Curl the rope to your shoulders, elbows pinned to your sides.\n" +
                "Lower slowly, keeping tension.",
            tipEs = "Al final de la subida puedes separar un poco los extremos de la cuerda para apretar más.",
            tipEn = "At the top you can pull the rope ends slightly apart for an extra squeeze."
        ),
        "machinecurl" to Guide(
            es = "Ajusta el asiento y apoya los brazos en el cojín, con las axilas al borde.\n" +
                "Sube las agarraderas hasta arriba doblando los codos.\n" +
                "Baja despacio hasta casi estirar los brazos.",
            en = "Adjust the seat and rest your arms on the pad, armpits at its edge.\n" +
                "Curl the handles up by bending your elbows.\n" +
                "Lower slowly until your arms are almost straight.",
            tipEs = "Alinea el codo con el eje de giro de la máquina: ahí se siente suave y parejo.",
            tipEn = "Line your elbow up with the machine's pivot: that's when it feels smooth and even."
        ),
        "reversecurl" to Guide(
            es = "De pie con la barra en las manos y las palmas hacia abajo.\n" +
                "Sube la barra hasta los hombros con los codos pegados al cuerpo.\n" +
                "Baja despacio hasta estirar los brazos.",
            en = "Stand holding the bar with your palms facing down.\n" +
                "Curl the bar to your shoulders, elbows pinned to your sides.\n" +
                "Lower slowly until your arms are straight.",
            tipEs = "Usarás menos peso que en el curl normal: este agarre carga antebrazos y muñecas.",
            tipEn = "You'll need less weight than regular curls: this grip loads the forearms and wrists."
        ),
        "curl21s" to Guide(
            es = "Haz 7 repeticiones solo de la mitad baja: desde brazos estirados hasta 90 grados.\n" +
                "Sigue con 7 solo de la mitad alta: desde 90 grados hasta los hombros.\n" +
                "Termina con 7 completas de abajo a arriba: 21 en total sin descanso.",
            en = "Do 7 reps of just the bottom half: from straight arms to 90 degrees.\n" +
                "Then 7 of just the top half: from 90 degrees to your shoulders.\n" +
                "Finish with 7 full reps bottom to top: 21 total, no rest.",
            tipEs = "Usa la mitad del peso de tu curl normal: las últimas 7 queman de verdad.",
            tipEn = "Use half your normal curl weight: the last 7 truly burn."
        ),
        "dragcurl" to Guide(
            es = "De pie con la barra frente a los muslos, palmas al frente.\n" +
                "\"Arrastra\" la barra pegada al cuerpo hacia arriba, llevando los codos hacia atrás.\n" +
                "Sube hasta la parte baja del pecho y baja por el mismo camino.",
            en = "Stand with the bar against your thighs, palms forward.\n" +
                "\"Drag\" the bar up your body, driving your elbows back behind you.\n" +
                "Reach your lower chest, then lower along the same path.",
            tipEs = "La barra roza la camiseta todo el recorrido: si se despega del cuerpo, ya es otro ejercicio.",
            tipEn = "The bar grazes your shirt the whole way: if it drifts away from your body, it's a different exercise."
        ),
        "zottman" to Guide(
            es = "Sube las mancuernas con las palmas hacia arriba, como un curl normal.\n" +
                "Arriba, gira las muñecas hasta dejar las palmas hacia abajo.\n" +
                "Baja despacio con palmas abajo y vuelve a girar para la siguiente repetición.",
            en = "Curl the dumbbells up with your palms facing up, like a regular curl.\n" +
                "At the top, rotate your wrists until your palms face down.\n" +
                "Lower slowly palms-down, then rotate back for the next rep.",
            tipEs = "Sube con el bíceps, baja con el antebrazo: dos ejercicios en uno.",
            tipEn = "Biceps on the way up, forearms on the way down: two exercises in one."
        ),
        "bayesiancurl" to Guide(
            es = "De espaldas a la polea baja, agarra el mango y da un paso al frente con el brazo atrás.\n" +
                "Haz el curl desde esa posición estirada, con el codo fijo junto al cuerpo.\n" +
                "Baja despacio hasta sentir el estiramiento y completa antes de cambiar de brazo.",
            en = "Facing away from the low pulley, grab the handle and step forward with your arm behind you.\n" +
                "Curl from that stretched position, elbow fixed at your side.\n" +
                "Lower slowly into the stretch; finish the set, then switch arms.",
            tipEs = "El bíceps trabaja estirado, igual que en el curl inclinado: peso moderado y control.",
            tipEn = "The biceps works from a stretch, like incline curls: moderate weight and control."
        ),
        // ── Tríceps ──
        "skull" to Guide(
            es = "Túmbate con la barra sujeta sobre el pecho, brazos estirados.\n" +
                "Baja la barra hacia la frente doblando solo los codos.\n" +
                "Extiende los codos para volver arriba sin mover los hombros.",
            en = "Lie down holding the bar above your chest, arms straight.\n" +
                "Lower the bar toward your forehead by bending only your elbows.\n" +
                "Extend your elbows to return, without moving your shoulders.",
            tipEs = "Los codos apuntan al techo y no se abren: si se abren, el peso es excesivo.",
            tipEn = "Elbows point at the ceiling and don't flare: if they flare, the weight is too heavy."
        ),
        "pushdown" to Guide(
            es = "De pie frente a la polea alta con la barra a la altura del pecho, codos pegados al cuerpo.\n" +
                "Empuja la barra hacia abajo hasta estirar del todo los brazos.\n" +
                "Deja subir despacio hasta la altura del pecho sin mover los codos.",
            en = "Stand at the high pulley with the bar at chest height, elbows pinned to your sides.\n" +
                "Push the bar down until your arms are fully straight.\n" +
                "Let it rise slowly back to chest height without your elbows moving.",
            tipEs = "Los codos son bisagras fijas pegadas al cuerpo: solo se mueven los antebrazos.",
            tipEn = "Your elbows are fixed hinges at your sides: only the forearms move."
        ),
        "overheadtri" to Guide(
            es = "De espaldas a la polea, sujeta la cuerda por detrás de la cabeza con los codos arriba.\n" +
                "Extiende los brazos al frente y arriba hasta estirarlos.\n" +
                "Regresa despacio hasta sentir el estiramiento del tríceps.",
            en = "Facing away from the pulley, hold the rope behind your head, elbows up.\n" +
                "Extend your arms forward and up until straight.\n" +
                "Return slowly until you feel the triceps stretch.",
            tipEs = "El tríceps trabaja estirado sobre la cabeza: es de los que más músculo construye.",
            tipEn = "The triceps works from a stretch overhead: one of the best mass builders."
        ),
        "closegrip" to Guide(
            es = "Túmbate en el banco y agarra la barra al ancho de los hombros, no más cerrado.\n" +
                "Baja la barra a la parte baja del pecho con los codos pegados al cuerpo.\n" +
                "Empuja hacia arriba hasta estirar los brazos.",
            en = "Lie on the bench and grip the bar shoulder-width, no closer.\n" +
                "Lower the bar to your lower chest with elbows tucked to your body.\n" +
                "Press back up until your arms are straight.",
            tipEs = "Agarre al ancho de hombros basta: juntar mucho las manos castiga las muñecas.",
            tipEn = "Shoulder-width grip is enough: squeezing your hands closer punishes the wrists."
        ),
        "benchdip" to Guide(
            es = "Manos en el borde del banco por detrás del cuerpo, piernas estiradas al frente.\n" +
                "Baja flexionando los codos hasta unos 90 grados, cerca del banco.\n" +
                "Empuja hasta estirar los brazos sin encoger los hombros.",
            en = "Hands on the bench edge behind you, legs extended in front.\n" +
                "Lower by bending your elbows to about 90 degrees, staying close to the bench.\n" +
                "Push back up to straight arms without shrugging your shoulders.",
            tipEs = "Pies más lejos = más difícil; rodillas dobladas = más fácil. Ajusta a tu nivel.",
            tipEn = "Feet further away = harder; bent knees = easier. Match it to your level."
        ),
        "ropepushdown" to Guide(
            es = "Sujeta la cuerda de la polea alta con las palmas enfrentadas, codos pegados.\n" +
                "Empuja hacia abajo y separa los extremos de la cuerda al final.\n" +
                "Deja subir despacio sin que los codos se despeguen.",
            en = "Grip the rope at the high pulley, palms facing each other, elbows pinned.\n" +
                "Push down and spread the rope ends apart at the bottom.\n" +
                "Let it rise slowly without your elbows drifting.",
            tipEs = "Ese giro final separando la cuerda es lo que la barra recta no te da.",
            tipEn = "That final spread of the rope is what a straight bar can't give you."
        ),
        "overheaddb" to Guide(
            es = "Sentado o de pie, sujeta una mancuerna con ambas manos sobre la cabeza.\n" +
                "Bájala por detrás de la cabeza doblando los codos.\n" +
                "Extiende los brazos hasta arriba sin abrir los codos.",
            en = "Seated or standing, hold one dumbbell overhead with both hands.\n" +
                "Lower it behind your head by bending your elbows.\n" +
                "Extend your arms back up without flaring your elbows.",
            tipEs = "Sujeta la mancuerna en forma de rombo con ambas palmas bajo el disco superior.",
            tipEn = "Cup the dumbbell with both palms under the top plate in a diamond grip."
        ),
        "kickbacktri" to Guide(
            es = "Inclina el tronco al frente con el codo pegado al cuerpo y doblado a 90 grados.\n" +
                "Extiende el brazo hacia atrás hasta estirarlo del todo.\n" +
                "Aguanta un segundo y regresa despacio sin bajar el codo.",
            en = "Hinge your torso forward with your elbow pinned at your side, bent 90 degrees.\n" +
                "Extend your arm straight back until fully locked.\n" +
                "Hold for a second, then return slowly without dropping the elbow.",
            tipEs = "El codo queda alto y quieto como una bisagra: si baja, se pierde todo el trabajo.",
            tipEn = "The elbow stays high and still like a hinge: if it drops, all the work is lost."
        ),
        "machinedip" to Guide(
            es = "Siéntate con la espalda pegada al respaldo y las manos en las agarraderas bajas.\n" +
                "Empuja hacia abajo hasta estirar los brazos.\n" +
                "Regresa despacio hasta que los codos queden a 90 grados.",
            en = "Sit with your back against the pad and hands on the low handles.\n" +
                "Press down until your arms are straight.\n" +
                "Return slowly until your elbows reach 90 degrees.",
            tipEs = "Hombros abajo y atrás: no los encojas hacia las orejas al empujar.",
            tipEn = "Shoulders down and back: don't shrug them toward your ears as you press."
        ),
        "diamondpushup" to Guide(
            es = "En posición de flexión, junta las manos bajo el pecho formando un diamante con índices y pulgares.\n" +
                "Baja el pecho hacia las manos con los codos pegados al cuerpo.\n" +
                "Empuja hasta estirar los brazos manteniendo el cuerpo recto.",
            en = "In push-up position, place your hands together under your chest, forming a diamond with fingers and thumbs.\n" +
                "Lower your chest to your hands with elbows tucked in.\n" +
                "Push back up to straight arms, body in a straight line.",
            tipEs = "Si es muy difícil, apóyate en las rodillas o eleva las manos en un banco.",
            tipEn = "If it's too hard, drop to your knees or elevate your hands on a bench."
        ),
        "onearmpushdown" to Guide(
            es = "Toma el mango de la polea alta con una mano, codo pegado al cuerpo.\n" +
                "Empuja hacia abajo hasta estirar el brazo.\n" +
                "Deja subir despacio y completa la serie antes de cambiar de brazo.",
            en = "Grab the high-pulley handle with one hand, elbow pinned to your side.\n" +
                "Push down until your arm is straight.\n" +
                "Let it rise slowly; finish the set, then switch arms.",
            tipEs = "A un brazo notas si un lado es más débil: empieza siempre por el débil.",
            tipEn = "One-arm work reveals a weaker side: always start with the weak one."
        ),
        "jmpress" to Guide(
            es = "Túmbate con la barra sobre el pecho, agarre al ancho de los hombros.\n" +
                "Baja la barra hacia la barbilla doblando los codos hacia adelante.\n" +
                "Extiende los codos para volver arriba, como mezcla de press cerrado y francés.",
            en = "Lie down with the bar over your chest, shoulder-width grip.\n" +
                "Lower the bar toward your chin, elbows folding forward.\n" +
                "Extend your elbows to press back up, like a mix of close-grip press and skull crusher.",
            tipEs = "Es un ejercicio técnico: apréndelo ligero viendo bien el video antes de cargar.",
            tipEn = "It's a technical lift: learn it light and watch the video closely before loading up."
        ),
        "dbskull" to Guide(
            es = "Túmbate con una mancuerna en cada mano sobre el pecho, palmas enfrentadas.\n" +
                "Baja las mancuernas junto a las orejas doblando solo los codos.\n" +
                "Extiende los brazos para volver arriba sin mover los hombros.",
            en = "Lie down with a dumbbell in each hand above your chest, palms facing each other.\n" +
                "Lower the dumbbells beside your ears by bending only your elbows.\n" +
                "Extend your arms back up without moving your shoulders.",
            tipEs = "Con mancuernas las muñecas giran libres: más cómodo que la barra si el codo molesta.",
            tipEn = "Dumbbells let your wrists rotate freely: easier on the elbows than a bar."
        ),
        "tatepress" to Guide(
            es = "Túmbate con las mancuernas sobre el pecho, palmas al frente y codos abiertos a los lados.\n" +
                "Baja las mancuernas hacia el centro del pecho, con los extremos casi tocándose.\n" +
                "Extiende los brazos para volver arriba.",
            en = "Lie down with the dumbbells above your chest, palms forward, elbows flared out.\n" +
                "Lower the dumbbells toward the middle of your chest, ends nearly touching.\n" +
                "Extend your arms to press back up.",
            tipEs = "Los codos van abiertos a propósito: es lo contrario del press francés clásico.",
            tipEn = "The flared elbows are intentional: it's the opposite of a classic skull crusher."
        ),
        // ── Core ──
        "plank" to Guide(
            es = "Apoya antebrazos y puntas de los pies, con el cuerpo en línea recta de cabeza a talones.\n" +
                "Aprieta abdomen y glúteos como si fueran a golpearte.\n" +
                "Aguanta respirando normal hasta completar el tiempo.",
            en = "Rest on your forearms and toes, body in a straight line from head to heels.\n" +
                "Brace your abs and glutes as if about to take a punch.\n" +
                "Hold, breathing normally, until time is up.",
            tipEs = "Ni cadera caída ni cadera en pico: mejor 20 segundos perfectos que un minuto torcido.",
            tipEn = "No sagging or piked hips: 20 perfect seconds beat a crooked minute."
        ),
        "crunch" to Guide(
            es = "Túmbate boca arriba con las rodillas flexionadas y las manos en el pecho o las sienes.\n" +
                "Despega solo los omóplatos del suelo, soltando el aire al subir.\n" +
                "Baja despacio sin apoyar del todo la cabeza entre repeticiones.",
            en = "Lie on your back with knees bent, hands on your chest or temples.\n" +
                "Lift only your shoulder blades off the floor, exhaling as you rise.\n" +
                "Lower slowly without fully resting your head between reps.",
            tipEs = "Nunca tires del cuello con las manos: la barbilla apunta al techo, no al pecho.",
            tipEn = "Never yank your neck with your hands: chin points at the ceiling, not your chest."
        ),
        "situp" to Guide(
            es = "Túmbate boca arriba con las rodillas flexionadas y los pies apoyados.\n" +
                "Sube todo el tronco hasta sentarte, soltando el aire.\n" +
                "Baja despacio vértebra a vértebra hasta el suelo.",
            en = "Lie on your back with knees bent and feet planted.\n" +
                "Curl your whole torso up to sitting, breathing out.\n" +
                "Lower slowly, vertebra by vertebra, back to the floor.",
            tipEs = "Si necesitas anclar los pies para subir, estás tirando de la cadera: hazlo más lento.",
            tipEn = "If you need your feet anchored to get up, your hip flexors are cheating: slow down."
        ),
        "cablecrunch" to Guide(
            es = "De rodillas frente a la polea alta, sujeta la cuerda junto a las orejas.\n" +
                "Flexiona el tronco llevando los codos hacia los muslos, soltando el aire.\n" +
                "Regresa despacio hasta sentir el estiramiento del abdomen.",
            en = "Kneel facing the high pulley, holding the rope beside your ears.\n" +
                "Crunch your torso down, bringing elbows toward your thighs, breathing out.\n" +
                "Return slowly until you feel your abs stretch.",
            tipEs = "La cadera queda quieta: el movimiento es enrollar el abdomen, no sentarse atrás.",
            tipEn = "Hips stay still: the move is curling your abs, not sitting back."
        ),
        "russiantwist" to Guide(
            es = "Siéntate con las rodillas flexionadas y el tronco inclinado atrás, espalda recta.\n" +
                "Gira el tronco llevando las manos (o un disco) de un lado al otro.\n" +
                "Controla cada giro sin rebotar.",
            en = "Sit with knees bent and torso leaned back, spine long.\n" +
                "Rotate your torso, moving your hands (or a plate) side to side.\n" +
                "Control each twist without bouncing.",
            tipEs = "Gira desde el tronco, no solo los brazos: el pecho apunta a donde van las manos.",
            tipEn = "Rotate from the torso, not just the arms: your chest points where your hands go."
        ),
        "legraise" to Guide(
            es = "Cuélgate de la barra con los brazos estirados y el cuerpo quieto.\n" +
                "Sube las piernas rectas hasta la horizontal, soltando el aire.\n" +
                "Baja despacio sin balancearte.",
            en = "Hang from the bar with straight arms, body still.\n" +
                "Raise your straight legs to horizontal, breathing out.\n" +
                "Lower slowly without swinging.",
            tipEs = "Versión fácil: sube las rodillas dobladas al pecho. Mismo músculo, menos palanca.",
            tipEn = "Easier version: raise bent knees to your chest. Same muscle, less leverage."
        ),
        "abwheel" to Guide(
            es = "De rodillas con la rueda bajo los hombros y el abdomen apretado.\n" +
                "Rueda al frente lo más lejos que controles sin arquear la lumbar.\n" +
                "Vuelve tirando con el abdomen, no con los brazos.",
            en = "Kneel with the wheel under your shoulders, core braced.\n" +
                "Roll forward as far as you can control without arching your lower back.\n" +
                "Return by pulling with your abs, not your arms.",
            tipEs = "Empieza con poco recorrido: si la lumbar se arquea, fuiste demasiado lejos.",
            tipEn = "Start with a short range: if your lower back arches, you went too far."
        ),
        "machinecrunch" to Guide(
            es = "Siéntate en la máquina con los pies sujetos y las manos en las agarraderas.\n" +
                "Flexiona el tronco al frente soltando el aire, apretando el abdomen.\n" +
                "Regresa despacio sin que las placas descansen.",
            en = "Sit in the machine with your feet secured and hands on the handles.\n" +
                "Crunch your torso forward, breathing out and squeezing your abs.\n" +
                "Return slowly without letting the plates rest.",
            tipEs = "El abdomen se entrena como cualquier músculo: sube el peso cuando llegues fácil a 15.",
            tipEn = "Abs train like any muscle: add weight once 15 reps feel easy."
        ),
        "declinesitup" to Guide(
            es = "Túmbate en el banco declinado con las piernas sujetas en los rodillos.\n" +
                "Sube el tronco hasta sentarte, soltando el aire.\n" +
                "Baja despacio y controlado hasta apoyar la espalda.",
            en = "Lie on the decline bench with your legs hooked under the pads.\n" +
                "Curl your torso up to sitting, breathing out.\n" +
                "Lower slowly and controlled until your back touches down.",
            tipEs = "Ajusta la inclinación a tu nivel: más declive = más difícil. Empieza suave.",
            tipEn = "Match the incline to your level: steeper = harder. Start gentle."
        ),
        "woodchopper" to Guide(
            es = "De pie de lado a la polea alta, agarra el mango con ambas manos.\n" +
                "Lleva las manos en diagonal hacia la rodilla contraria girando el tronco.\n" +
                "Regresa despacio y completa la serie antes de cambiar de lado.",
            en = "Stand side-on to the high pulley, holding the handle with both hands.\n" +
                "Pull your hands diagonally toward the opposite knee, rotating your torso.\n" +
                "Return slowly; finish the set, then switch sides.",
            tipEs = "Los brazos van casi rectos: el giro nace del tronco, con los pies pivotando.",
            tipEn = "Arms stay nearly straight: the rotation comes from your torso, feet pivoting."
        ),
        "sideplank" to Guide(
            es = "Apóyate sobre un antebrazo, con el cuerpo de lado y los pies apilados.\n" +
                "Sube la cadera hasta formar una línea recta de cabeza a pies.\n" +
                "Aguanta el tiempo y cambia de lado.",
            en = "Prop yourself on one forearm, body sideways, feet stacked.\n" +
                "Lift your hips until your body forms a straight line from head to feet.\n" +
                "Hold for time, then switch sides.",
            tipEs = "Versión fácil: apoya la rodilla de abajo en el suelo. La línea recta no se negocia.",
            tipEn = "Easier version: rest your bottom knee on the floor. The straight line is non-negotiable."
        ),
        "mountainclimber" to Guide(
            es = "En plancha alta con las manos bajo los hombros y el cuerpo recto.\n" +
                "Lleva una rodilla al pecho y cámbiala rápido por la otra.\n" +
                "Alterna a ritmo constante sin subir la cadera.",
            en = "In a high plank with hands under shoulders, body straight.\n" +
                "Drive one knee to your chest, then quickly switch legs.\n" +
                "Alternate at a steady pace without your hips rising.",
            tipEs = "La cadera baja y quieta: si sube en pico, frena el ritmo.",
            tipEn = "Hips stay low and level: if they pike up, slow the pace."
        ),
        "deadbug" to Guide(
            es = "Boca arriba con los brazos al techo y las rodillas dobladas a 90 grados en el aire.\n" +
                "Baja despacio un brazo atrás y la pierna contraria al frente, sin tocar el suelo.\n" +
                "Regresa y repite con el otro par, alternando.",
            en = "On your back with arms to the ceiling and knees bent 90 degrees in the air.\n" +
                "Slowly lower one arm overhead and the opposite leg forward, without touching down.\n" +
                "Return and repeat with the other pair, alternating.",
            tipEs = "La espalda baja queda pegada al suelo TODO el tiempo: esa es la única regla.",
            tipEn = "Your lower back stays glued to the floor the WHOLE time: that's the only rule."
        ),
        "birddog" to Guide(
            es = "En cuatro puntos, con las manos bajo los hombros y las rodillas bajo la cadera.\n" +
                "Extiende a la vez un brazo al frente y la pierna contraria atrás.\n" +
                "Aguanta dos segundos, regresa y alterna de lado.",
            en = "On all fours, hands under shoulders, knees under hips.\n" +
                "Extend one arm forward and the opposite leg back at the same time.\n" +
                "Hold two seconds, return, and alternate sides.",
            tipEs = "Imagina un vaso de agua en tu lumbar: que no se derrame ni un poco.",
            tipEn = "Imagine a glass of water on your lower back: don't spill a drop."
        ),
        "bicyclecrunch" to Guide(
            es = "Boca arriba con las manos en las sienes y las piernas en el aire.\n" +
                "Lleva un codo hacia la rodilla contraria mientras estiras la otra pierna.\n" +
                "Alterna los lados en un pedaleo controlado.",
            en = "On your back with hands at your temples and legs in the air.\n" +
                "Bring one elbow toward the opposite knee while extending the other leg.\n" +
                "Alternate sides in a controlled pedaling motion.",
            tipEs = "Lento y girando bien el tronco: pedalear rápido solo cansa el cuello.",
            tipEn = "Slow, with a full torso twist: fast pedaling only tires your neck."
        ),
        "reversecrunch" to Guide(
            es = "Túmbate boca arriba con las manos apoyadas a los lados del cuerpo.\n" +
                "Sube las rodillas hacia el pecho despegando la cadera del suelo.\n" +
                "Baja las piernas despacio sin llegar a apoyar los pies.",
            en = "Lie on your back with your hands resting beside your body.\n" +
                "Bring your knees toward your chest, lifting your hips off the floor.\n" +
                "Lower your legs slowly without letting your feet touch down.",
            tipEs = "El movimiento es de la cadera, no de las piernas: no cojas impulso con los pies.",
            tipEn = "The movement comes from your hips, not your legs: don't swing your feet for momentum."
        ),

        // ── Casa: peso corporal ──
        "kneepushup" to Guide(
            es = "Apoya las rodillas en el suelo (mejor sobre una toalla) y las manos algo más abiertas que los hombros.\n" +
                "Baja el pecho hacia el suelo con el cuerpo recto desde las rodillas a la cabeza.\n" +
                "Empuja hasta estirar los brazos sin sacar la cadera hacia arriba.",
            en = "Kneel on the floor (a towel helps) with your hands slightly wider than your shoulders.\n" +
                "Lower your chest toward the floor keeping a straight line from knees to head.\n" +
                "Push back up until your arms are straight without piking your hips.",
            tipEs = "Es la versión para empezar: cuando saques 15 repeticiones limpias, pasa a las flexiones normales.",
            tipEn = "This is the starter version: once you hit 15 clean reps, move on to full push-ups."
        ),
        "declinepushup" to Guide(
            es = "Pon los pies sobre una silla o el sofá y las manos en el suelo, algo más abiertas que los hombros.\n" +
                "Baja el pecho hacia el suelo con el cuerpo recto y los codos a unos 45 grados.\n" +
                "Empuja hasta estirar los brazos, apretando el abdomen para no arquear la espalda.",
            en = "Put your feet on a chair or sofa and your hands on the floor, slightly wider than your shoulders.\n" +
                "Lower your chest toward the floor with a straight body and elbows at about 45 degrees.\n" +
                "Push back up until your arms are straight, bracing your abs so your back doesn't arch.",
            tipEs = "Cuanto más alto pongas los pies, más trabaja la parte alta del pecho y el hombro.",
            tipEn = "The higher your feet, the more your upper chest and shoulders work."
        ),
        "superman" to Guide(
            es = "Túmbate boca abajo con los brazos estirados al frente y las piernas juntas.\n" +
                "Levanta a la vez brazos, pecho y piernas unos centímetros del suelo.\n" +
                "Aguanta un segundo arriba y baja despacio.",
            en = "Lie face down with your arms stretched out in front and your legs together.\n" +
                "Lift your arms, chest and legs a few inches off the floor at the same time.\n" +
                "Hold for a second at the top and lower slowly.",
            tipEs = "Mira al suelo todo el rato: si echas la cabeza atrás, te cargas el cuello.",
            tipEn = "Keep looking at the floor: throwing your head back only strains your neck."
        ),
        "bwsquat" to Guide(
            es = "De pie con los pies a la anchura de los hombros y las puntas ligeramente hacia afuera.\n" +
                "Baja la cadera atrás y abajo, como si fueras a sentarte, hasta que los muslos queden paralelos al suelo.\n" +
                "Sube empujando con los talones y estira del todo la cadera arriba.",
            en = "Stand with your feet shoulder-width apart and toes turned slightly out.\n" +
                "Push your hips back and down, as if sitting on a chair, until your thighs are parallel to the floor.\n" +
                "Drive back up through your heels and fully extend your hips at the top.",
            tipEs = "Si pierdes el equilibrio, estira los brazos al frente como contrapeso.",
            tipEn = "If you lose balance, stretch your arms out in front as a counterweight."
        ),
        "bwlunge" to Guide(
            es = "De pie, da un paso largo hacia adelante con una pierna.\n" +
                "Baja la rodilla de atrás hasta casi tocar el suelo, con el tronco recto.\n" +
                "Empuja con la pierna de adelante para volver y cambia de lado.",
            en = "Standing tall, take a long step forward with one leg.\n" +
                "Lower your back knee until it almost touches the floor, keeping your torso upright.\n" +
                "Push through your front leg to come back and switch sides.",
            tipEs = "La rodilla de adelante no debe pasarse mucho de la punta del pie: alarga el paso si te pasa.",
            tipEn = "Your front knee shouldn't travel far past your toes: take a longer step if it does."
        ),
        "standingkickback" to Guide(
            es = "De pie, apóyate con las manos en una pared o el respaldo de una silla.\n" +
                "Lleva una pierna hacia atrás estirada, apretando el glúteo arriba.\n" +
                "Baja despacio sin apoyar el pie y repite antes de cambiar de lado.",
            en = "Stand and rest your hands on a wall or the back of a chair.\n" +
                "Drive one straight leg back, squeezing your glute at the top.\n" +
                "Lower slowly without touching down, then repeat before switching sides.",
            tipEs = "No arquees la espalda para subir más la pierna: el rango lo pone el glúteo, no la lumbar.",
            tipEn = "Don't arch your back to lift the leg higher: the range comes from your glute, not your lower back."
        ),

        // ── Casa: banda elástica ──
        "bandchestpress" to Guide(
            es = "Pasa la banda por detrás de la espalda, a la altura de las axilas, y sujeta un extremo en cada mano.\n" +
                "Empuja las manos al frente hasta estirar los brazos, juntándolas un poco.\n" +
                "Vuelve despacio hasta que las manos queden a la altura del pecho.",
            en = "Run the band across your back at armpit height and hold one end in each hand.\n" +
                "Press your hands forward until your arms are straight, bringing them slightly together.\n" +
                "Return slowly until your hands are back at chest height.",
            tipEs = "Si la banda queda floja al final, dale una vuelta más a las manos para tensarla.",
            tipEn = "If the band goes slack at the end, wrap it around your hands once more to add tension."
        ),
        "bandcrossover" to Guide(
            es = "Fija la banda a la altura del pecho en una puerta o un poste y agarra los extremos.\n" +
                "Con los codos algo doblados, junta las manos al frente cruzándolas un poco.\n" +
                "Abre los brazos despacio hasta notar el estiramiento del pecho.",
            en = "Anchor the band at chest height on a door or post and grab both ends.\n" +
                "With slightly bent elbows, bring your hands together in front, crossing them a little.\n" +
                "Open your arms slowly until you feel the stretch in your chest.",
            tipEs = "Mantén el codo con la misma apertura todo el recorrido: si lo doblas más, se vuelve un press.",
            tipEn = "Keep the same elbow angle throughout: bending more turns it into a press."
        ),
        "bandrow" to Guide(
            es = "Pisa el centro de la banda y sujeta los extremos con los brazos estirados.\n" +
                "Con la espalda recta y el pecho arriba, tira de los codos hacia atrás pegados al cuerpo.\n" +
                "Estira despacio los brazos controlando la vuelta de la banda.",
            en = "Stand on the middle of the band and hold both ends with your arms straight.\n" +
                "With a flat back and chest up, pull your elbows back close to your body.\n" +
                "Straighten your arms slowly, controlling the band on the way back.",
            tipEs = "Piensa en juntar los omóplatos, no en tirar con los brazos.",
            tipEn = "Think about squeezing your shoulder blades together rather than pulling with your arms."
        ),
        "bandcurl" to Guide(
            es = "Pisa el centro de la banda y agarra los extremos con las palmas hacia adelante.\n" +
                "Sube las manos hacia los hombros doblando solo el codo.\n" +
                "Baja despacio hasta estirar del todo los brazos.",
            en = "Stand on the middle of the band and grab both ends with your palms facing forward.\n" +
                "Curl your hands up toward your shoulders, bending only at the elbow.\n" +
                "Lower slowly until your arms are fully straight.",
            tipEs = "Pega los codos al cuerpo: si se van hacia adelante, el bíceps descansa.",
            tipEn = "Keep your elbows pinned to your sides: if they drift forward, your biceps get a rest."
        ),
        "bandsquat" to Guide(
            es = "Pisa la banda con los pies a la anchura de los hombros y pasa los extremos por encima de los hombros.\n" +
                "Baja la cadera atrás y abajo hasta que los muslos queden paralelos al suelo.\n" +
                "Sube empujando con los talones contra la tensión de la banda.",
            en = "Stand on the band with feet shoulder-width apart and bring both ends over your shoulders.\n" +
                "Push your hips back and down until your thighs are parallel to the floor.\n" +
                "Drive up through your heels against the band's tension.",
            tipEs = "La banda tira más arriba que abajo: si arriba se queda corta, acorta la banda pisándola más.",
            tipEn = "The band pulls hardest at the top: if it feels too easy there, shorten it by standing further in."
        ),
        "bandcalf" to Guide(
            es = "Sentado o de pie, pasa la banda por la planta del pie y sujeta los extremos con las manos.\n" +
                "Empuja la punta del pie hacia abajo estirando el tobillo contra la banda.\n" +
                "Vuelve despacio hasta notar el estiramiento del gemelo.",
            en = "Seated or standing, loop the band under the ball of your foot and hold both ends.\n" +
                "Push your toes down, extending your ankle against the band.\n" +
                "Return slowly until you feel the stretch in your calf.",
            tipEs = "El gemelo aguanta mucho: haz series de 15–20 repeticiones y aprieta un segundo arriba.",
            tipEn = "Calves take a lot of work: do sets of 15–20 reps and squeeze for a second at the top."
        )
    )

    private fun guide(exercise: String): Guide? = GUIDES[exercise]

    /** Pasos de técnica en el idioma del usuario; vacío si no hay guía (p. ej. personalizados). */
    fun stepsFor(exercise: String, locale: Locale): List<String> {
        val g = guide(exercise) ?: return emptyList()
        return (if (locale.language == "en") g.en else g.es).split('\n')
    }

    /** Consejo para novatos en el idioma del usuario, o null si no hay guía. */
    fun tipFor(exercise: String, locale: Locale): String? {
        val g = guide(exercise) ?: return null
        return if (locale.language == "en") g.tipEn else g.tipEs
    }

    /**
     * Búsqueda de YouTube limitada a videos de menos de 4 minutos
     * (sp=EgIYAQ==). Se abre con un Intent en la app de YouTube o el
     * navegador: FORJA no necesita el permiso de internet.
     */
    fun videoSearchUrl(exercise: String, locale: Locale): String {
        val name = ExerciseCatalog.nameOf(exercise, locale)
            .replace(Regex("\\s*\\([^)]*\\)"), "") // fuera aclaraciones tipo "(máquina)" o "(seg)"
        val query =
            if (locale.language == "en") "how to $name proper form"
            else "cómo hacer $name técnica"
        return "https://www.youtube.com/results?search_query=" +
            URLEncoder.encode(query, "UTF-8") + "&sp=EgIYAQ%3D%3D"
    }
}
