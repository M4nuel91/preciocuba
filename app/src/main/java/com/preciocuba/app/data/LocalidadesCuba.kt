package com.preciocuba.app.data

import java.text.Normalizer

/** Localidad de Cuba (municipio, ciudad, pueblo o barrio) con coordenadas. */
data class Localidad(
    val nombre: String,
    val provincia: String,
    val lat: Double,
    val lng: Double,
    val poblacion: Int
)

/**
 * Catalogo completo de localidades de Cuba generado desde GeoNames (CU.zip):
 * municipios, ciudades, pueblos y barrios, con provincia y coordenadas.
 * Alimenta el selector de ubicacion del perfil (busqueda por texto y GPS).
 */
object LocalidadesCuba {

    val lista: List<Localidad> by lazy { parsear() }

    /** Nombres ya normalizados (sin acentos, minusculas): se calculan una sola vez. */
    private val normalizados: List<String> by lazy { lista.map { normalizar(it.nombre) } }

    private fun parsear(): List<Localidad> {
        val salida = ArrayList<Localidad>(listaTotal)
        chunks.joinToString("\n").lineSequence().forEach { linea ->
            if (linea.isBlank()) return@forEach
            val p = linea.split('|')
            salida.add(
                Localidad(
                    nombre = p[0],
                    provincia = p[1],
                    lat = p[2].toDouble(),
                    lng = p[3].toDouble(),
                    poblacion = p[4].toIntOrNull() ?: 0
                )
            )
        }
        return salida
    }

    private const val listaTotal = 16067

    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()

    /** Busca por nombre sin importar acentos ni mayusculas. Texto vacio = mas pobladas. */
    fun buscar(texto: String, limite: Int = 60): List<Localidad> {
        val q = normalizar(texto.trim())
        // Se ordena por indice con claves precalculadas: evitar normalizar en el
        // comparador hace que escribir no congele la pantalla.
        val indices = if (q.isEmpty()) lista.indices.toList()
        else lista.indices.filter { normalizados[it].contains(q) }
        val ordenados = indices.sortedWith(
            compareBy<Int> {
                if (q.isNotEmpty() && normalizados[it].startsWith(q)) 0 else 1
            }.thenByDescending { lista[it].poblacion }
        )
        return ordenados.take(limite).map { lista[it] }
    }

    /** Localidad mas cercana a unas coordenadas. */
    fun masCercana(lat: Double, lng: Double): Localidad? {
        var mejor: Localidad? = null
        var mejorD2 = Double.MAX_VALUE
        for (l in lista) {
            val dLat = l.lat - lat
            val dLng = (l.lng - lng) * 0.92
            val d2 = dLat * dLat + dLng * dLng
            if (d2 < mejorD2) {
                mejorD2 = d2
                mejor = l
            }
        }
        return mejor
    }

    /** Distancia aproximada en metros entre dos puntos (formula de Haversine). */
    fun distanciaMetros(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLng / 2) * Math.sin(dLng / 2)
        return 6371000.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }

    private val chunks = listOf(
        """Abajo|Artemisa|23.01667|-82.61667|0
Abraham Lincoln|Artemisa|22.79905|-82.79672|0
Abreu|Artemisa|22.75|-82.58333|0
Abreu|Artemisa|22.8112|-82.77862|0
Acueducto|Artemisa|22.8|-82.58333|0
Aguacate|Artemisa|22.67164|-82.92754|0
Aguacate|Artemisa|22.75|-82.85|0
Aguacate|Artemisa|22.97028|-82.61455|0
Aguacate|Artemisa|22.65894|-82.91139|0
Aguacate|Artemisa|22.67138|-82.92798|0
Ahocinado|Artemisa|22.85|-83.31667|0
Aizcorbe|Artemisa|22.73333|-82.95|0
Algarrobo|Artemisa|22.81667|-82.51667|0
Alonso Cayado|Artemisa|22.88333|-82.71667|0
Alquízar|Artemisa|22.80474|-82.58381|15275
Alto San Francisco|Artemisa|22.77321|-83.11734|0
Amaro|Artemisa|22.81667|-82.53333|0
Amaro|Artemisa|22.81667|-82.48333|0
Amistad|Artemisa|22.82278|-82.5775|0
América|Artemisa|22.96397|-83.05053|0
América Libre|Artemisa|22.85416|-82.57747|0
Anafe|Artemisa|22.95845|-82.56859|0
Anafe Matahambre|Artemisa|22.96701|-82.57167|0
Andrés|Artemisa|22.83333|-82.53333|0
Angelita|Artemisa|22.88333|-82.46667|0
Angosta|Artemisa|22.98437|-82.79515|0
Angostura|Artemisa|22.73333|-82.58333|0
Anita|Artemisa|22.86667|-82.66667|0
Antonio Maceo|Artemisa|22.95|-82.51667|0
Antonio Maceo|Artemisa|22.84821|-82.63079|0
Antoñico|Artemisa|22.98333|-82.55|0
Aranjuez|Artemisa|22.75318|-82.48295|0
Ariguanabo|Artemisa|22.92361|-82.5391|0
Armonía|Artemisa|22.86667|-82.53333|0
Arresto|Artemisa|22.92129|-82.94872|0
Arroyo El Loro|Artemisa|22.76662|-83.13425|0
Arroyo Grande|Artemisa|22.70337|-83.07183|0
Arroyo Grande|Artemisa|22.70255|-83.07336|0
Arroyo Naranjo|Artemisa|22.78724|-83.24772|0
Arroyo Salado|Artemisa|22.89205|-83.15799|0
Arroyo Seco|Artemisa|22.74461|-83.2845|0
Arroyo de Piedra|Artemisa|22.88333|-83.31667|0
Artemisa|Artemisa|22.81366|-82.75814|68073
Ascención|Artemisa|22.80362|-82.95504|0
Asentista|Artemisa|22.96746|-82.94971|0
Asiento de Cacarajícara|Artemisa|22.826|-83.25643|0
Asiento de Cacarajícara|Artemisa|22.82581|-83.25616|0
Aspiro|Artemisa|22.70097|-83.16353|0
Astón|Artemisa|22.77735|-82.684|0
Ateje|Artemisa|22.69752|-83.11458|0
Augusto César Sandino|Artemisa|22.97947|-82.90318|0
Auxilio|Artemisa|22.76667|-82.8|0
Bachimplan|Artemisa|22.95681|-82.57122|0
Badón|Artemisa|22.80755|-82.73304|0
Bagatela|Artemisa|22.83333|-82.56667|0
Bahía Honda|Artemisa|22.90333|-83.15994|19834
Balbosa|Artemisa|22.75|-83.05|0
Balkán|Artemisa|22.95482|-82.55289|0
Banes|Artemisa|23.00701|-82.62655|0
Baralt|Artemisa|22.81667|-82.56667|0
Barbosa Norte|Artemisa|22.73512|-83.03697|0
Barbosa Sur|Artemisa|22.73015|-83.03586|0
Barnet|Artemisa|22.74197|-82.55328|0
Barreto|Artemisa|22.81667|-82.53333|0
Barrio Fría|Artemisa|22.77778|-83.00611|0
Barrio Obrero|Artemisa|22.79086|-82.79481|0
Batey Viejo|Artemisa|22.69732|-83.01323|0
Bauta|Artemisa|22.9821|-82.54764|45768
Bayate|Artemisa|22.74113|-82.93793|0
Begoña|Artemisa|22.95198|-82.82892|0
Beneficiencia|Artemisa|22.87026|-83.10591|0
Benjamín|Artemisa|22.82778|-82.70694|0
Bentre|Artemisa|23.03078|-82.54374|0
Benzoni|Artemisa|22.88333|-83.15|0
Berrocal|Artemisa|23.0|-82.5|0
Berta María|Artemisa|22.75931|-82.45965|0
Betancourt|Artemisa|22.89731|-83.09121|0
Bezain|Artemisa|22.65583|-82.91306|0
Blanca Arena|Artemisa|22.95352|-83.10888|0
Blanquizal|Artemisa|22.94134|-82.63605|0
Boca de Cajío|Artemisa|22.7232|-82.46942|0
Borgitas|Artemisa|22.85272|-82.55818|0
Borrego|Artemisa|22.90017|-82.96955|0
Bramales|Artemisa|22.97898|-83.033|0
Breto|Artemisa|22.73616|-82.62087|0
Buena Esperanza|Artemisa|22.82955|-82.47975|0
Buena Suerte|Artemisa|22.78793|-82.8284|0
Buena Suerte|Artemisa|22.80462|-82.81191|0
Buena Vista|Artemisa|22.71667|-83.05|0
Buena Vista|Artemisa|22.74934|-83.01029|0
Buena Vista|Artemisa|22.94472|-82.95369|0
Buenavista|Artemisa|22.75|-82.81667|0
Cabañas|Artemisa|22.97944|-82.92214|5894
Cachasera|Artemisa|22.96529|-83.04313|0
Caimito|Artemisa|22.71667|-83.05|0
Caimito|Artemisa|22.95218|-82.59816|0
Cajero|Artemisa|22.85|-82.51667|0
Calderín|Artemisa|22.82121|-82.79415|0
Calderín|Artemisa|22.80539|-82.90847|0
Calderón|Artemisa|22.79381|-82.56669|0
Calero|Artemisa|22.83333|-82.51667|0
California|Artemisa|22.85084|-82.67337|0
Calipso|Artemisa|22.77633|-82.72141|0
Callejón Portugués|Artemisa|22.77923|-82.78703|0
Camarones Abajo|Artemisa|22.87996|-83.13742|0
Camarones Arriba|Artemisa|22.85997|-83.11449|0
Campo de Tiro|Artemisa|22.69906|-83.2141|0
Candelaria|Artemisa|22.73851|-82.95954|12675
Candito|Artemisa|22.77805|-83.00099|0
Cangrejeras|Artemisa|23.04301|-82.51242|0
Capellanías|Artemisa|22.86257|-82.66906|0
Capetillo|Artemisa|22.71667|-83.03333|0
Carambola|Artemisa|22.76667|-83.01553|0
Carambola|Artemisa|22.76373|-83.01451|0
Careaga|Artemisa|22.84213|-82.77639|0
Carenero|Artemisa|22.97042|-83.15358|0
Caridad|Artemisa|22.8|-82.58333|0
Carmelina|Artemisa|22.7|-83.08333|0
Carmen|Artemisa|23.00722|-82.50861|0
Carmen|Artemisa|22.74746|-82.65204|0
Carranza|Artemisa|23.01452|-82.69892|0
Carrillo|Artemisa|22.88333|-82.65|0
Casagne|Artemisa|22.68333|-83.13333|0
Casalduc|Artemisa|22.81139|-82.62159|0
Casas Viejas|Artemisa|22.86667|-82.48333|0
Cascada|Artemisa|22.72429|-83.19864|0
Castillo|Artemisa|22.74033|-83.01272|0
Cayado|Artemisa|22.88634|-82.71011|0
Cayajabos|Artemisa|22.86472|-82.85528|0
Cayo Coro|Artemisa|22.97612|-82.95356|0
Cayo La Rosa|Artemisa|22.93669|-82.54854|0
Cayo Largo|Artemisa|22.7603|-82.90966|0
Cayo Lenin|Artemisa|23.00102|-82.74862|0
Cayo Mango|Artemisa|22.7429|-82.80185|0
Cayo Negrito|Artemisa|22.99223|-83.01905|0
Cayo del Medio|Artemisa|23.01028|-82.77333|0
Cañonero|Artemisa|22.76136|-82.55497|0
Ceiba Gorda|Artemisa|22.70659|-83.15739|0
Ceiba del Agua|Artemisa|22.87772|-82.63721|0
Chapotín|Artemisa|22.8308|-82.7743|0
Chapotín|Artemisa|22.84126|-82.76404|0
Chincha Coja|Artemisa|22.70339|-83.05827|0
Chirigota|Artemisa|22.69009|-83.09977|0
Ciro Redondo|Artemisa|22.77847|-83.1253|0
Ciudad Industrial Uno|Artemisa|22.73309|-82.86987|0
Clara Estrella|Artemisa|22.92194|-82.46889|0
Clavellina|Artemisa|22.74028|-83.01361|0
Club Campestre|Artemisa|23.00803|-82.50846|0
Coblet|Artemisa|22.80679|-82.91575|0
Colegio Belén Los Curas|Artemisa|23.04159|-82.59848|0
Collazo|Artemisa|22.83761|-82.54666|0
Collazo|Artemisa|22.75822|-82.80975|0
Colmenar|Artemisa|22.97072|-82.68237|0
Colón|Artemisa|22.83802|-82.93762|0
Concepción|Artemisa|22.85|-82.51667|0
Conchita|Artemisa|23.0|-82.55|0
Concordia|Artemisa|22.75904|-82.59892|0
Conformidad|Artemisa|22.88333|-82.63333|0
Conformidad|Artemisa|22.73333|-82.51667|0
Constancia|Artemisa|22.76667|-82.51667|0
Constancia|Artemisa|22.77389|-82.48028|0
Constancia|Artemisa|22.80139|-82.76956|0
Copey|Artemisa|22.83333|-82.55|0
Corojal|Artemisa|22.96104|-83.20367|625
Corojalito|Artemisa|22.97238|-83.19179|0
Corral de la Palma|Artemisa|22.73333|-83.25|0
Corrales|Artemisa|23.05|-82.53333|0
Corrales|Artemisa|22.91667|-82.53333|0
Corralillo|Artemisa|22.95491|-82.53673|0
Crucero La Choricera|Artemisa|22.92987|-82.65956|0
Crucero de la Jutía|Artemisa|22.73222|-83.19979|0
Cruz|Artemisa|22.97999|-82.70919|0
Cuartel Coronel Hevia|Artemisa|22.73333|-82.63333|0
Cuartelito|Artemisa|22.81821|-82.78641|0
Cuatro Caballerías|Artemisa|22.73333|-82.48333|0
Cuatro Caminos|Artemisa|22.78333|-82.58333|0
Cuatro Caminos|Artemisa|22.84274|-82.85202|0
Cuatro Caminos|Artemisa|22.84122|-82.85352|0
Cuatro Caminos|Artemisa|22.70414|-83.03716|0
Cuatro Caminos de Guajaibón|Artemisa|23.00278|-82.66111|0
Cuatro Caminos de Quintana|Artemisa|22.96687|-82.63834|0
Cuatro Hermanos|Artemisa|22.76278|-82.50389|0
Cuatro Vientos|Artemisa|22.97182|-83.02454|0
Cuba Libre|Artemisa|22.76226|-82.49354|0
Cuca|Artemisa|22.88333|-82.66667|0
Curva El Porvenir|Artemisa|22.86316|-82.71679|0
Curva Mendieta|Artemisa|22.98333|-82.53333|0
Cutey|Artemisa|22.74792|-82.89289|0
Círculo Social|Artemisa|23.0055|-82.55179|0
Dagame|Artemisa|22.79643|-82.66041|0
Dagame Nuevo|Artemisa|22.76836|-82.66617|0
Delicias de Mango Jobo|Artemisa|22.7|-83.08333|0
Delirio|Artemisa|23.02939|-82.52792|0
Desengaño|Artemisa|22.91667|-82.9|0
Desengaño|Artemisa|22.83333|-82.71667|0
Desengaño|Artemisa|22.81667|-82.63333|0
Desengaño|Artemisa|23.00864|-82.61803|0
Dolores|Artemisa|22.9|-82.61667|0
Dolores|Artemisa|22.85|-82.76667|0
Dolores Seborucal|Artemisa|22.88333|-82.56667|0
Dominguillo|Artemisa|22.76204|-82.48552|0
Dominica|Artemisa|22.97535|-82.88865|0
Don Julio|Artemisa|22.95222|-82.55306|0
Don Mariano Norte|Artemisa|22.99149|-82.62131|0
Don Mariano Sur|Artemisa|22.98259|-82.61965|0
Don Roberto|Artemisa|22.94339|-82.63105|0
Dos Hermanos|Artemisa|22.85|-82.48333|0
Dos Hermanos|Artemisa|22.75|-82.58333|0
Dos Hermanos|Artemisa|22.98636|-82.87746|0
Dulfo|Artemisa|22.78333|-82.71667|0
Eduardo García Lavandero|Artemisa|22.84498|-82.76124|0
Eficacia|Artemisa|22.93611|-82.44972|0
Eficacia|Artemisa|22.91025|-82.7165|0
El Aguacate|Artemisa|22.86667|-82.53333|0
El Alambre|Artemisa|22.91084|-83.00367|0
El Alemán|Artemisa|22.93556|-83.06444|0
El Bejerano|Artemisa|22.80726|-82.61047|0
El Bosque|Artemisa|22.93374|-82.43697|0
El Brillante|Artemisa|22.81667|-82.55|0
El Brinche|Artemisa|22.847|-82.53386|0
El Brujito|Artemisa|22.81667|-83.05|0
El Brujo|Artemisa|22.83873|-82.68423|0
El Brujo|Artemisa|22.83189|-83.0971|0
El Cafetal|Artemisa|23.04105|-82.52132|0
El Cafetal|Artemisa|22.97227|-82.53756|0
El Campamento|Artemisa|22.84733|-82.56246|0
El Canal de los Pinos|Artemisa|22.68809|-83.06738|0
El Capricho|Artemisa|22.88962|-82.62881|0
El Carabinero|Artemisa|23.0|-82.68333|0
El Carmen|Artemisa|22.7|-83.1|0
El Carmen|Artemisa|22.81729|-82.54387|0
El Carmen|Artemisa|22.79376|-82.94|0
El Carmen|Artemisa|22.82037|-82.82494|0
El Cayo|Artemisa|22.73589|-82.95264|0
El Cañón|Artemisa|22.84258|-82.5038|0
El Cebadero|Artemisa|22.97336|-82.48274|0
El Cedro|Artemisa|22.79662|-82.59332|0
El Chacón|Artemisa|22.91143|-82.72947|0
El Chalet|Artemisa|22.81926|-82.7809|0
El Chino Licor|Artemisa|22.58991|-82.95936|0
El Clavel|Artemisa|23.00629|-82.54601|0
El Coco|Artemisa|22.71667|-83.1|0
El Coco|Artemisa|22.75117|-82.8132|0
El Cocuyo|Artemisa|22.66988|-83.01379|0
El Corojal|Artemisa|22.70366|-82.8566|0
El Cosechero|Artemisa|22.73333|-82.86667|0
El Cristo|Artemisa|22.75447|-82.60528|0
El Cuarentenario|Artemisa|22.98035|-82.97788|0
El Cuartón de Miguel|Artemisa|22.92461|-82.96946|0
El Cura|Artemisa|22.93236|-82.92988|0
El Curro|Artemisa|22.8454|-82.56558|0
El Delirio|Artemisa|22.83333|-82.53333|0
El Derumbadero|Artemisa|22.78333|-83.08333|0
El Descanso|Artemisa|22.8054|-82.8036|0
El Desquite|Artemisa|22.80847|-82.86086|0
El Destino|Artemisa|22.91667|-82.46667|0
El Destino|Artemisa|22.86667|-82.66667|0
El Destino|Artemisa|22.87674|-82.8012|0
El Desvelo|Artemisa|22.81714|-82.81815|0
El Establo|Artemisa|22.8746|-82.87417|0
El Ferro|Artemisa|22.85|-82.55|0
El Francés|Artemisa|22.61969|-82.9204|0
El Fénix|Artemisa|23.00833|-82.63416|0
El Gabriel|Artemisa|22.81579|-82.46254|0
El Gallito|Artemisa|22.73606|-82.95687|0
El Gato|Artemisa|22.85|-82.58333|0
El Infierno|Artemisa|22.98333|-82.61667|0
El Inglés|Artemisa|22.8286|-82.90499|0
El Jagüey|Artemisa|22.78333|-82.95|0
El Jagüey|Artemisa|22.65|-83.13333|0
El Jardín|Artemisa|22.74634|-82.95477|0
El Jobo|Artemisa|22.89302|-82.79576|0
El Junco|Artemisa|22.73866|-82.51694|0
El Junco|Artemisa|22.73901|-82.51692|0
El Justo|Artemisa|22.70965|-83.10026|0
El Laborioso|Artemisa|22.75478|-82.51005|0
El Llano|Artemisa|22.85286|-83.14042|0
El Mambí|Artemisa|22.59296|-82.9527|0
El Mamey|Artemisa|22.91667|-82.51667|0
El Mameyal|Artemisa|22.77306|-83.33415|0
El Mameyal|Artemisa|22.79395|-83.10495|0
El Mango|Artemisa|22.88333|-82.48333|0
El Mango|Artemisa|22.75|-83.05|0
El Mango|Artemisa|22.66667|-83.13333|0
El Mango|Artemisa|22.77|-82.95639|0
El Maní|Artemisa|22.70571|-83.06628|0
El Marañón|Artemisa|23.0164|-82.55084|0
El Martillo|Artemisa|22.95064|-82.90042|0
El Martillo|Artemisa|22.95094|-82.9011|0
El Matadero|Artemisa|22.99559|-82.5272|0
El Mayorquín|Artemisa|22.79367|-82.54456|0
El Mirador|Artemisa|22.93333|-82.96667|0
El Mirador|Artemisa|22.88286|-82.85828|0
El Modelo|Artemisa|22.72112|-83.06479|0
El Moro|Artemisa|22.72734|-83.02887|0
El Muelle|Artemisa|22.97939|-83.01763|0
El Muelle|Artemisa|22.97944|-83.0168|0
El Naranjal|Artemisa|22.86667|-82.53333|0
El Nivel|Artemisa|22.88333|-82.63333|0
El Oasis|Artemisa|22.91667|-82.68333|0
El Ocuje|Artemisa|22.7|-83.11667|0
El Oeste|Artemisa|22.7|-83.05|0
El Palmar|Artemisa|22.88333|-82.53333|0
El Palmar|Artemisa|22.76667|-82.5|0
El Palmar|Artemisa|22.66795|-83.0924|0
El Palomar|Artemisa|23.02428|-82.50232|0
El Panamá|Artemisa|22.81667|-82.5|0
El Paraíso|Artemisa|22.93195|-82.81124|0
El Paraíso|Artemisa|22.89883|-82.70677|0
El Paraíso|Artemisa|22.85269|-82.77632|0
El Paraíso|Artemisa|22.86938|-82.63953|0
El Pelvir|Artemisa|22.86667|-82.56667|0
El Pilar|Artemisa|22.88333|-82.63333|0
El Pinar de la Deseada|Artemisa|22.54453|-83.02966|0
El Porvenir|Artemisa|22.76877|-83.02115|0
El Prado|Artemisa|22.82726|-82.571|0
El Punto|Artemisa|22.75|-82.6|0
El Rancho|Artemisa|22.89149|-82.82319|0
El Recreo|Artemisa|22.9|-82.53333|0
El Recurso|Artemisa|22.81516|-82.6339|0
El Recurso Avícola|Artemisa|22.82252|-82.63637|0
El Retiro|Artemisa|22.85778|-82.63167|0
El Retiro|Artemisa|22.81667|-82.83333|0
El Roble|Artemisa|22.82732|-83.14133|0
El Rosario|Artemisa|22.77051|-82.59383|0
El Rosario|Artemisa|22.76699|-83.11856|0
El Rosario|Artemisa|22.7|-83.11667|0
El Rosario|Artemisa|22.90409|-82.88563|0
El Río|Artemisa|22.976|-83.11233|0
El Salado|Artemisa|23.03648|-82.60168|0
El Setenta y Seis y Medio de la Central|Artemisa|22.73153|-82.87982|0
El Socorro|Artemisa|22.76678|-83.01869|0
El Sostenido|Artemisa|22.77634|-83.00961|0
El Suset|Artemisa|22.82025|-82.81137|0
El Tejar|Artemisa|22.68333|-83.11667|0
El Tejar|Artemisa|22.7229|-83.02707|0
El Tomequín|Artemisa|22.83333|-82.55|0
El Toro|Artemisa|22.70098|-83.27558|0
El Tívoli|Artemisa|22.88317|-82.80848|0
El Valle|Artemisa|22.88387|-82.47448|0
El Valle|Artemisa|22.88333|-82.48333|0
El Veinte de Soroa|Artemisa|22.75617|-82.97591|0
El Volador|Artemisa|22.88756|-83.22476|0
Emilia|Artemisa|23.0|-82.55|0
Encamita|Artemisa|22.93048|-82.7025|0
Encarnita|Artemisa|22.93276|-82.70851|0
Encrucijada|Artemisa|22.92889|-82.89306|0
Entronque El Pitirre|Artemisa|22.83629|-82.73932|0
Entronque La Muralla|Artemisa|22.70396|-83.06571|0
Entronque Santa Isabel|Artemisa|22.97458|-82.8756|0
Entronque de Cristino|Artemisa|22.94466|-83.0391|0
Entronque de Orozco|Artemisa|22.93965|-83.04051|0
Entronque de San Agustín|Artemisa|22.93204|-83.00737|0
Ernesto Torres|Artemisa|22.95221|-82.76931|0
Esperanza|Artemisa|22.93333|-82.51667|0
Esperanza|Artemisa|22.78333|-82.51667|0
Esperanza|Artemisa|22.68333|-83.11667|0
Esquina El Brujito|Artemisa|22.78958|-83.04761|0
Esquivel|Artemisa|22.80654|-83.018|0
Estrada|Artemisa|22.98387|-82.67219|0
Etiopía|Artemisa|22.77487|-82.4819|0
Falcon|Artemisa|23.02179|-82.6152|0
Falcón|Artemisa|22.78642|-82.457|0
Falero|Artemisa|22.99372|-82.71099|0
Favorito|Artemisa|22.88281|-82.73743|0
Felicidad|Artemisa|22.8|-82.53333|0
Fierro|Artemisa|22.66319|-83.19384|0
Figueras|Artemisa|22.91667|-82.45|0
Flor de Cuba|Artemisa|22.78389|-82.58583|0
Flor de Cuba|Artemisa|22.76667|-82.46667|0
Florencio Morejón|Artemisa|22.6782|-83.20071|0
Florencio Morejón|Artemisa|22.7019|-83.0602|0
Frank País|Artemisa|22.83045|-82.50438|0
Fría|Artemisa|23.00315|-82.99848|0
Fría|Artemisa|23.00298|-82.99847|0
Frías|Artemisa|22.77763|-82.99935|0
Galope|Artemisa|22.73327|-82.9057|0
García|Artemisa|22.75|-82.5|0
Garrifero|Artemisa|22.9|-82.48333|0
Genético del Oeste|Artemisa|23.02552|-82.60532|0
Gerabel|Artemisa|22.92751|-82.67968|0
Ginebra|Artemisa|22.78726|-82.95603|0
Godinez|Artemisa|23.0436|-82.55523|0
Godínez|Artemisa|22.72674|-82.96062|0
Godínez|Artemisa|23.00842|-82.60544|0
Gotera|Artemisa|22.90528|-82.56583|0
Govea|Artemisa|22.91106|-82.44372|0
Graciela|Artemisa|22.88333|-82.5|0
Granado|Artemisa|22.6549|-82.91394|0
Granados|Artemisa|22.85|-82.56667|0
Granma|Artemisa|23.01966|-82.83141|0
Guachinango|Artemisa|22.92098|-82.58701|0
Guadalupe|Artemisa|22.7849|-82.66179|0
Guanajay|Artemisa|22.92615|-82.68686|25258
Guanímar|Artemisa|22.73667|-82.60722|0
Guanímar|Artemisa|22.68756|-82.65467|0
Guasimal|Artemisa|22.93043|-82.9745|0
Guayabal|Artemisa|22.92311|-82.61845|0
Guillermo García|Artemisa|22.95734|-82.46928|0
Guzmán|Artemisa|22.75126|-82.77263|0
Gómez|Artemisa|22.8|-82.5|0
Güira de Melena|Artemisa|22.79688|-82.50651|69879
Habana Libre|Artemisa|23.01512|-82.60834|0
Harlem|Artemisa|22.92229|-83.19562|0
Hatuey|Artemisa|22.86326|-82.74059|0
Herederos de M. Blanco|Artemisa|22.83333|-82.85|0
Hevia|Artemisa|22.88444|-82.72889|0
Honduras|Artemisa|22.81667|-82.56667|0
Hoyo Colorado|Artemisa|22.96667|-82.53333|0
Humara|Artemisa|22.7|-83.05|0
Inclán|Artemisa|23.02224|-82.5638|0
Incubadora|Artemisa|22.7175|-82.86297|0
Inducción|Artemisa|22.79124|-82.65839|0
Ingenio Nuevo|Artemisa|22.81808|-82.66527|0
Ingenito|Artemisa|22.97295|-82.73849|0
Iraola|Artemisa|22.83333|-82.63333|0
Isidro de Armas|Artemisa|22.75446|-82.95217|0
Itabo|Artemisa|22.80017|-82.89163|0
Jabaco|Artemisa|22.94055|-82.72935|0
Jagua Picada|Artemisa|22.9|-83.25|0
Jardín|Artemisa|22.82279|-82.80933|0
Jejenes|Artemisa|22.63758|-82.90586|0
Jejenes|Artemisa|22.63778|-82.90598|0
Jesús María|Artemisa|22.86564|-82.77933|0
Jesús María|Artemisa|22.7863|-82.78227|0
Jesús María y José|Artemisa|22.91518|-82.69844|0
Jorge Díaz|Artemisa|22.83333|-82.48333|0
Josefina Dos|Artemisa|22.97522|-82.85747|0
Josefina Uno|Artemisa|22.97328|-82.85804|0
José Martí|Artemisa|22.68606|-83.01165|0
Juan Ginebra|Artemisa|22.79267|-82.94916|0
Juan Jorge Soto|Artemisa|22.59797|-82.92283|0
Juan Manuel Márquez|Artemisa|22.92698|-82.48422|0
Juan de la Torre|Artemisa|22.81738|-82.9252|0
Juncal|Artemisa|22.7576|-82.81041|0
Juventud|Artemisa|22.8|-82.56667|0
Jóse Méndeza|Artemisa|22.6|-82.91667|0
La Adela|Artemisa|22.75|-83.05|0
La Aguada|Artemisa|23.02068|-82.76071|0
La Agustina|Artemisa|22.79722|-82.70778|0
La Aldea|Artemisa|22.99307|-83.0157|0
La Altura|Artemisa|22.94267|-83.27497|0
La Angelita|Artemisa|22.74154|-83.182|0
La Angelita|Artemisa|22.79892|-82.93444|0
La Arabia|Artemisa|22.83586|-82.77974|0
La Asunción|Artemisa|22.6475|-83.13222|0
La Aurelia|Artemisa|22.96463|-82.56496|0
La Aurora|Artemisa|23.03828|-82.55136|0
La Batalla|Artemisa|22.78639|-82.83103|0
La Belencita|Artemisa|22.88333|-82.65|0
La Boca|Artemisa|23.02217|-82.75293|0
La Cachimba|Artemisa|22.7686|-82.49494|0
La Cachimba|Artemisa|22.7356|-82.85478|0
La Campana|Artemisa|22.85|-82.51667|0
La Campana|Artemisa|22.76935|-82.71755|0
La Campana|Artemisa|22.75444|-82.56833|0
La Cana|Artemisa|22.88326|-82.70942|0
La Candelaria|Artemisa|22.84667|-82.53528|0
La Candelaria|Artemisa|22.76667|-82.75|0
La Canoa|Artemisa|22.77527|-82.79281|0
La Caoba|Artemisa|22.94905|-83.1986|0
La Caoba|Artemisa|22.85989|-83.04847|0
La Capilla|Artemisa|22.76276|-82.76427|0
La Caridad|Artemisa|22.91667|-82.73333|0
La Caridad|Artemisa|22.86667|-82.66667|0
La Caridad|Artemisa|22.72492|-83.07297|0
La Carlota|Artemisa|22.86934|-82.76041|0
La Carlota|Artemisa|22.78139|-82.67|0
La Catalina|Artemisa|23.00997|-82.65419|0
La Catalina|Artemisa|23.00979|-82.65395|0
La Catalina|Artemisa|22.88283|-82.75128|0
La Cataluña|Artemisa|22.73183|-82.63944|0
La Cañada|Artemisa|22.82374|-82.5027|0
La Ceiba|Artemisa|22.88333|-82.63333|0
La Ceiba|Artemisa|22.68333|-83.11667|0
La Ceiba|Artemisa|22.93247|-82.43188|0
La Ceiba|Artemisa|22.74218|-83.03655|0
La Ceiba|Artemisa|22.80814|-83.10367|0
La Chafarina|Artemisa|22.72613|-82.45343|0
La China|Artemisa|22.72615|-82.87744|0
La Chirigota|Artemisa|22.87223|-82.6279|0
La Choricera|Artemisa|22.93208|-82.65628|0
La Clarita|Artemisa|22.87654|-82.71016|0
La Clemencia|Artemisa|22.81688|-82.71337|0
La Concepción|Artemisa|22.83333|-82.66667|0
La Conchita|Artemisa|22.96346|-82.91009|0
La Conchita|Artemisa|22.64879|-83.13447|0
La Cornelia|Artemisa|22.8635|-83.06699|0
La Coronela|Artemisa|22.97963|-82.63069|0
La Coronela|Artemisa|22.6755|-83.13761|0
La Coronela|Artemisa|22.98249|-82.6501|0
La Cubana|Artemisa|22.75|-82.6|0
La Cucaracha|Artemisa|22.73988|-82.59831|0
La Cuchara|Artemisa|22.72611|-82.46889|0
La Cuchilla|Artemisa|22.80388|-82.72221|0
La Cuchilla|Artemisa|22.80259|-82.56729|0
La Curva|Artemisa|22.7908|-82.79455|0
La Curva|Artemisa|22.95112|-83.04286|0
La Curva de Santa María|Artemisa|22.76549|-82.80016|0
La Dama|Artemisa|22.87146|-83.08719|0
La Diana|Artemisa|22.78333|-82.55|0
La Doncella|Artemisa|22.86667|-83.33333|0
La Elena|Artemisa|22.77252|-82.79195|0
La Empresa|Artemisa|22.75653|-82.61734|0
La Encarnación|Artemisa|22.97379|-82.58749|0
La Encrucijada|Artemisa|22.85|-82.55|0
La Encrucijada|Artemisa|22.91231|-82.46854|0
La Ernestina|Artemisa|23.00556|-82.51694|0
La Ernestina|Artemisa|23.00762|-82.51937|0
La Esperanza|Artemisa|22.91667|-82.51667|0
La Esperanza|Artemisa|22.91667|-82.45|0
La Esperanza|Artemisa|22.9|-83.26667|0
La Esperanza|Artemisa|22.8|-82.53333|0
La Esperanza|Artemisa|22.86688|-82.73426|0
La Esperanza|Artemisa|22.78738|-82.82973|0
La Esperanza|Artemisa|22.87407|-82.66611|0
La Esperanza|Artemisa|22.83963|-83.08295|0
La Esperanza|Artemisa|22.84314|-82.85084|0
La Estancia|Artemisa|22.97121|-82.7446|0
La Estrella|Artemisa|22.66667|-83.11667|0
La Estrella|Artemisa|22.73734|-82.63298|0
La Europa|Artemisa|22.73556|-82.60805|0
La Faustina|Artemisa|22.95485|-82.52196|0
La Felicia|Artemisa|22.84449|-82.57243|0
La Flora|Artemisa|22.77193|-82.99629|0
La Flora|Artemisa|22.76985|-82.99014|0
La Forestal|Artemisa|22.83066|-83.18912|0
La Fortuna|Artemisa|22.9|-82.53333|0
La Frontera|Artemisa|22.8|-82.55|0
La Gabriela|Artemisa|22.8|-82.76667|0
La Georgina|Artemisa|22.91667|-83.26667|0
La Gertrudis|Artemisa|22.97653|-83.05687|0
La Gloria|Artemisa|22.8|-82.48333|0
La Gloria|Artemisa|22.83048|-82.90437|0
La Gloria|Artemisa|22.73108|-83.22638|0
La Graciela|Artemisa|22.86667|-82.6|0
La Granada|Artemisa|22.82212|-82.82196|0
La Granja|Artemisa|22.91899|-82.69076|0
La Guitarra|Artemisa|22.86667|-82.53333|0
La Guásima|Artemisa|22.86667|-82.65|0
La Herradura|Artemisa|23.00939|-82.93386|0
La Hoya|Artemisa|22.80007|-83.13715|0
La Industria|Artemisa|22.86667|-82.55|0
La Inesita|Artemisa|22.72981|-83.00118|0
La Infancia|Artemisa|22.88071|-83.09064|0
La Isleta|Artemisa|22.69745|-83.14483|0
La Jabita|Artemisa|22.72712|-83.23733|0
La Josefa|Artemisa|22.94297|-82.95226|0
La Josefita|Artemisa|22.88333|-82.46667|0
La Juana|Artemisa|22.86667|-82.68333|0
La Juana|Artemisa|22.73555|-83.07893|0
La Juanilla|Artemisa|22.75|-82.58333|0
La Juanita|Artemisa|22.87135|-82.64305|0
La Juanita|Artemisa|22.73996|-82.82873|0
La Julia|Artemisa|22.73333|-82.6|0
La Jutiera|Artemisa|22.97139|-82.73763|0
La Jutillera|Artemisa|22.96667|-82.75|0
La Jutía|Artemisa|22.79624|-83.04152|0
La Lechuza|Artemisa|22.90589|-83.01686|0
La Lima|Artemisa|22.82132|-82.84228|0
La Loma|Artemisa|22.83556|-82.50972|0
La Loma|Artemisa|22.85761|-82.68225|0
La Loma|Artemisa|23.04043|-82.56962|0
La Lomita|Artemisa|22.73001|-83.08101|0
La Luisa|Artemisa|22.85|-82.55|0
La Luisa|Artemisa|22.8|-82.73333|0
La Luisa|Artemisa|22.83615|-82.87748|0
La Luz|Artemisa|22.76667|-82.78333|0
La Luz|Artemisa|22.72475|-82.6405|0
La Manuela|Artemisa|22.86716|-82.75073|0
La Maravilla|Artemisa|22.82203|-82.57337|0
La Margarita|Artemisa|22.94575|-82.48884|0
La Mariana|Artemisa|22.89735|-82.70522|0
La Mariana|Artemisa|22.79796|-82.91762|0
La Mariana|Artemisa|22.83784|-82.75586|0
La Matilde|Artemisa|22.95|-82.48333|0
La Matilde|Artemisa|22.69833|-82.96861|0
La Minerva|Artemisa|22.7702|-82.7286|0
La Mirita|Artemisa|22.82074|-82.83499|0
La Mirita|Artemisa|22.82114|-82.8359|0
La Molina|Artemisa|22.97051|-82.6976|0
La Mosca|Artemisa|22.91225|-82.69913|0
La Muralla|Artemisa|22.739|-83.09403|0
La Muñeca|Artemisa|22.74777|-82.81455|0
La Nena|Artemisa|22.79445|-82.72829|0
La Nenita|Artemisa|22.86369|-82.75353|0
La Ofelia|Artemisa|22.91667|-82.7|0
La Ofelia|Artemisa|22.73548|-82.83455|0
La Onelia|Artemisa|22.7752|-82.46116|0
La Ortigosa|Artemisa|22.98612|-83.09602|0
La Osa|Artemisa|22.7675|-82.57944|0
La Palma|Artemisa|22.7292|-82.48818|0
La Paloma|Artemisa|22.89599|-82.78937|0
La Parra|Artemisa|22.86667|-82.53333|0
La Pastora|Artemisa|22.86667|-82.66667|0
La Pastora|Artemisa|22.81667|-82.65|0
La Pastora|Artemisa|22.87127|-82.88084|0
La Paz|Artemisa|22.81667|-82.61667|0
La Paz|Artemisa|22.74464|-82.60036|0
La Pelada|Artemisa|22.72917|-83.16714|0
La Pelaéz|Artemisa|22.83935|-82.70432|0
La Perla|Artemisa|22.85668|-82.78922|0
La Perla|Artemisa|22.74538|-82.907|0
La Picadora|Artemisa|22.74045|-82.98655|0
La Plata|Artemisa|22.96356|-82.93366|0
La Puente|Artemisa|22.77714|-82.66088|0
La Puerta|Artemisa|22.73333|-82.96667|0
La Rafaela|Artemisa|22.78457|-82.70122|0
La Reserva|Artemisa|22.91667|-82.55|0
La Reserva|Artemisa|22.85|-82.55|0
La Reunión|Artemisa|22.86197|-82.75138|0
La Rosa|Artemisa|22.85|-82.53333|0
La Rosita|Artemisa|22.79674|-83.03589|0
La Rosita|Artemisa|22.92767|-82.69643|0
La Rotunda|Artemisa|22.82158|-82.74127|0
La Sabana|Artemisa|22.99556|-82.69744|0
La Salud|Artemisa|22.76667|-82.53333|0
La Serafina|Artemisa|22.81667|-82.71667|0
La Sierra|Artemisa|22.92356|-82.78317|0
La Sierra|Artemisa|22.92259|-82.78564|0
La Soledad|Artemisa|22.77633|-83.07834|0
La Teresa|Artemisa|22.95804|-83.06687|0
La Teresita|Artemisa|22.89542|-83.08561|0
La Terminal de Aspiro|Artemisa|22.70704|-83.18446|0
La Tita|Artemisa|22.84531|-82.85449|0
La Tomasa|Artemisa|22.96327|-82.78372|0
La Tomasita|Artemisa|22.86667|-82.65|0
La Tomasita|Artemisa|22.93028|-82.7751|0
La Tranquilidad|Artemisa|22.69932|-83.21791|0
La Tumba|Artemisa|22.83559|-82.88389|0
La Unión|Artemisa|22.91667|-83.28333|0
La Unión|Artemisa|22.86204|-83.15956|0
La Unión|Artemisa|22.73889|-82.83068|0
La Victoria|Artemisa|22.95|-82.58333|0
La Victoria|Artemisa|22.71498|-83.11736|0
La Victoria|Artemisa|22.94895|-82.93058|0
La Vigía|Artemisa|22.78333|-82.5|0
La Vigía|Artemisa|22.73333|-83.01667|0
La Vigía|Artemisa|22.94221|-82.96027|0
La Yagua|Artemisa|22.81667|-82.48333|0
La Zaga|Artemisa|22.81667|-82.6|0
La Zona|Artemisa|22.97552|-83.14879|0
Laborí|Artemisa|22.71681|-83.01885|0
Laborí|Artemisa|22.8042|-82.92039|0
Las Abras|Artemisa|22.95498|-82.62992|0
Las Cañas|Artemisa|22.80771|-82.71044|0
Las Charcas|Artemisa|22.76482|-82.78025|0
Las Cinco Casitas|Artemisa|23.03813|-82.55079|0
Las Cochinatas|Artemisa|22.86667|-83.33333|0
Las Cuatros Hermanas|Artemisa|22.88333|-82.6|0
Las Delicias|Artemisa|22.95|-82.61667|0
Las Delicias|Artemisa|22.83333|-82.56667|0
Las Delicias|Artemisa|22.87753|-82.71358|0
Las Delicias|Artemisa|22.92957|-82.94158|0
Las Delicias|Artemisa|22.7553|-82.9443|0
Las Diez Caballerías|Artemisa|22.91667|-83.16667|0
Las Lágrimas|Artemisa|22.69326|-83.07249|0
Las Mangas|Artemisa|22.7557|-82.8078|0
Las Mangas|Artemisa|22.96785|-82.83261|0
Las Marianas|Artemisa|22.66669|-83.11677|0
Las Marías|Artemisa|22.81611|-82.68949|0
Las Mercedes|Artemisa|22.91082|-82.69172|0
Las Mercedes|Artemisa|22.96667|-82.55|0
Las Mercedes|Artemisa|22.91861|-82.57778|0
Las Mercedes|Artemisa|22.86667|-82.65|0
Las Mercedes|Artemisa|22.75|-82.75|0
Las Mercedes|Artemisa|22.7|-83.15|0
Las Mercedes|Artemisa|22.84904|-82.56563|0
Las Mercedes|Artemisa|22.98082|-82.73753|0
Las Mercedes|Artemisa|22.82531|-82.89898|0
Las Mercedes|Artemisa|22.85355|-82.8556|0
Las Mercedes Camelias|Artemisa|22.9|-82.58333|0
Las Ortegas|Artemisa|22.74772|-83.0738|0
Las Piedras|Artemisa|22.86667|-82.65|0
Las Pozas|Artemisa|22.86837|-83.29754|0
Las Tecas|Artemisa|22.71996|-83.01984|0
Las Treinta|Artemisa|22.89802|-83.19563|0
Las Tres Ceibas|Artemisa|22.86667|-82.48333|0
Las Tres Virtudes|Artemisa|22.93333|-82.61667|0
Laurel|Artemisa|22.83333|-82.58333|0
Lauzán|Artemisa|22.88333|-82.51667|0
Leal|Artemisa|22.83333|-82.48333|0
Leiva|Artemisa|22.98219|-82.69214|0
Leiva|Artemisa|22.98941|-82.68353|0
Leopoldo Reyes|Artemisa|22.68331|-83.10439|0
Lima|Artemisa|22.85|-82.5|0
Loma Colorada|Artemisa|22.66191|-83.18431|0
Loma Colorada del Mambí|Artemisa|22.58976|-82.95089|0
Loma de San Pedro|Artemisa|22.95583|-82.50635|0
Loma del Bar|Artemisa|22.93182|-82.98625|0
Loma del Entronque|Artemisa|22.94577|-83.03892|0
Lombillo|Artemisa|22.97667|-82.47697|0
Los Barrios|Artemisa|22.7|-83.16667|0
Los Cabreras|Artemisa|22.92863|-82.6639|0
Los Cayos|Artemisa|22.83118|-83.19811|0
Los Chirino|Artemisa|22.75731|-83.31546|0
Los Cocos|Artemisa|22.71383|-82.96327|0
Los Congos|Artemisa|22.95689|-82.75761|0
Los Hernández|Artemisa|22.7886|-82.99458|0
Los Hoyos|Artemisa|22.81848|-83.05602|0
Los Macías|Artemisa|22.9662|-82.548|0
Los Mangos|Artemisa|22.85|-82.65|0
Los Mangos|Artemisa|22.9693|-82.65097|0
Los Mireles|Artemisa|22.93491|-82.64738|0
Los Naranjos|Artemisa|22.75|-82.81667|0
Los Naranjos|Artemisa|22.91336|-82.58516|0
Los Naranjos Sur|Artemisa|22.84071|-82.62759|0
Los Núñez|Artemisa|22.92065|-83.24731|0
Los Pinos|Artemisa|22.69929|-83.06433|0
Los Pocitos|Artemisa|22.73675|-82.94405|0
Los Pozos|Artemisa|22.70985|-83.04839|0
Los Siete Remedios|Artemisa|22.68331|-82.87144|0
Los Tumbos|Artemisa|22.80558|-83.09608|0
Los Tumbos|Artemisa|22.80545|-83.09569|0
Los Ángeles|Artemisa|22.92861|-82.45917|0
Lugo|Artemisa|22.68723|-83.12869|0
Luis Quiñones|Artemisa|22.85136|-83.16579|0
López Peña|Artemisa|22.63076|-83.16881|0
Macagual|Artemisa|22.97503|-82.75653|0
Macasta|Artemisa|23.00379|-82.5167|0
Machuca|Artemisa|22.79576|-83.21799|0
Machurrucutu|Artemisa|23.03449|-82.50067|0
Macondo|Artemisa|22.85876|-82.56044|0
Macurije|Artemisa|22.80654|-83.18619|0
Macurán|Artemisa|22.75|-82.98333|0
Majana|Artemisa|22.73821|-82.7988|0
Majín|Artemisa|22.79738|-82.7742|0
Malagamba|Artemisa|22.83333|-82.53333|0
Mambo|Artemisa|22.8682|-83.01105|0
Mamoncillo|Artemisa|22.78018|-82.94876|0
Manantiales|Artemisa|22.82097|-83.11701|0
Mangas de Río Grande|Artemisa|22.74878|-82.81509|0
Mango Bonito|Artemisa|22.83983|-83.04794|0
Mango Dulce|Artemisa|22.73587|-82.9053|0
Mango Jobo|Artemisa|22.69408|-83.08613|0
Mantilla|Artemisa|22.99732|-82.66664|0
Manuel Fajardo|Artemisa|22.63619|-82.9895|0
Manuelita|Artemisa|22.92709|-82.98781|0
Manuelita|Artemisa|22.76796|-83.0227|0
Maquinaria|Artemisa|22.70199|-82.86399|0
Maravilla Roja|Artemisa|22.75024|-82.73974|0
Maravillas Rojas|Artemisa|22.75045|-82.73986|0
Mariel|Artemisa|22.98976|-82.75422|28987
Marinero|Artemisa|22.8|-82.55|0
Marquesa|Artemisa|23.04396|-82.50475|0
Marquetti|Artemisa|22.75903|-82.563|0
Martín Mesa|Artemisa|22.95389|-82.72694|0
María Luisa|Artemisa|22.97875|-82.74306|0
María Minas|Artemisa|22.97601|-83.02171|0
María Teresa|Artemisa|22.83333|-82.7|0
María del Carmen|Artemisa|22.91667|-82.45|0
María del Carmen|Artemisa|23.04504|-82.50634|0
María la O|Artemisa|22.81667|-82.55|0
Matienzo|Artemisa|22.85399|-82.82473|0
Matojo|Artemisa|22.79136|-82.80922|0
Matías|Artemisa|22.86667|-83.26667|0
Mayarí|Artemisa|22.66423|-83.00648|0
Mendive|Artemisa|22.90506|-82.76049|0
Menelao Mora|Artemisa|23.02866|-82.64659|0
Menéndez|Artemisa|22.75|-82.71667|0
Mercedita|Artemisa|22.96687|-83.21591|0
Mi Rancho|Artemisa|22.93191|-82.44504|0
Mi Refugio|Artemisa|22.74482|-82.97033|0
Miranda|Artemisa|23.01347|-82.7336|0
Mocho de Jagüey|Artemisa|22.78796|-83.14969|0
Modesto Serrano|Artemisa|22.71609|-83.094|0
Montaña|Artemisa|22.9078|-83.14158|0
Monte Negro|Artemisa|22.73336|-82.86438|0
Montoto Collazo|Artemisa|22.7632|-82.80264|0
Morejón|Artemisa|22.85966|-82.6826|0
Morenita|Artemisa|22.72889|-82.48528|0
Morán|Artemisa|22.67751|-83.19605|0
Morán|Artemisa|22.83014|-82.77867|0
Muelle Punta de Piedra|Artemisa|22.92181|-83.16727|0
Mujica|Artemisa|23.01475|-82.74275|0
Narigueta|Artemisa|22.81667|-82.55|0
Navarrete|Artemisa|22.96819|-82.95862|0
Navarro|Artemisa|22.78333|-82.56667|0
Nazareno|Artemisa|22.92644|-82.65759|0
Nazareno|Artemisa|22.91492|-83.12231|0
Nazareno Dos|Artemisa|22.93334|-83.09173|0
Nenita|Artemisa|22.78333|-82.83333|0
Neptuno|Artemisa|22.76036|-82.72645|0
Niceto Pérez|Artemisa|22.73731|-83.24219|0
Niña Bonita|Artemisa|23.04253|-82.51867|0
Niña Bonita|Artemisa|22.79016|-82.77502|0
Noa|Artemisa|22.88333|-82.66667|0
Nodarse|Artemisa|22.75|-82.73333|0
Nodarse|Artemisa|22.68333|-83.13333|0
Noroña|Artemisa|22.95578|-82.69796|0
Novedades|Artemisa|22.83518|-82.5928|0
Nuestra Señora de Regla|Artemisa|22.81667|-82.58333|0
Nuestra Señora del Cobre|Artemisa|22.83333|-82.75|0
Nueva Empresa|Artemisa|22.88333|-82.61667|0
Nueva Empresa|Artemisa|22.85328|-82.48882|0
Nueva Esperanza|Artemisa|22.85099|-82.72907|0
Nuevo|Artemisa|22.93707|-83.30682|0
Nuevo Mariel|Artemisa|23.01796|-82.70957|0
Nuevo Proyecto|Artemisa|22.67159|-83.14509|0
Número Cinco|Artemisa|22.9204|-83.2368|0
Núñez|Artemisa|22.91667|-83.23333|0
Oceguera|Artemisa|22.76889|-82.87485|0
Ofelia|Artemisa|22.86031|-82.7373|0
Ojo de Agua|Artemisa|22.90766|-82.48164|0
Ojo de Agua|Artemisa|22.72469|-82.64057|0
Ojo de Agua|Artemisa|22.72777|-82.84684|0
Ojo de Agua|Artemisa|22.75814|-83.10961|0
Ojo de Agua|Artemisa|22.75831|-83.11007|0
Ojo de Agua|Artemisa|22.72876|-82.84743|0
Ojo de Agua|Artemisa|22.93253|-82.69268|0
Oliva|Artemisa|22.7|-83.06667|0
Oriental|Artemisa|22.85|-82.55|0
Oriente|Artemisa|22.8|-82.65|0
Orlando Nodarse|Artemisa|22.95604|-82.7689|0
Orlando Nodarse|Artemisa|22.91018|-82.70118|0
Orozco|Artemisa|22.96131|-83.03508|0
Pablo Torres|Artemisa|22.83585|-82.7562|0
Palafox|Artemisa|22.85|-82.55|0
Palma Sola|Artemisa|22.73657|-83.02755|0
Palmarito|Artemisa|22.75079|-82.82778|0
Palomares|Artemisa|22.91667|-82.55|0
Palomino Viejo|Artemisa|23.00611|-82.58444|0
Palucha|Artemisa|22.75|-82.51667|0
Pancho Cabrera|Artemisa|22.83333|-82.48333|0
Paradero de Mangas|Artemisa|22.78244|-82.83702|0
Paraíso|Artemisa|22.8|-82.51667|0
Pasto Rico|Artemisa|22.68915|-82.90536|0
Pastorita|Artemisa|22.84748|-82.69572|0
Patricio Lumumba|Artemisa|22.93434|-83.19934|0
Paula|Artemisa|22.74033|-82.98938|0
Pedrales|Artemisa|22.81255|-83.16633|0
Pedregal|Artemisa|22.75311|-82.67031|0
Pedro Camejo|Artemisa|22.65268|-83.07268|0
Pedro Días|Artemisa|22.78333|-82.46667|0
Pedro Díaz|Artemisa|22.78062|-82.47845|0
Pelegua|Artemisa|22.70889|-83.11503|0
Pellejero|Artemisa|22.93444|-82.595|0
Pendencia|Artemisa|22.75|-82.65|0
Pepe García|Artemisa|22.86239|-82.69568|0
Perfecto|Artemisa|23.0089|-82.60005|0
Perfecto Lacosta|Artemisa|23.00259|-82.66631|0
Persevere|Artemisa|22.78333|-82.55|0
Pestana|Artemisa|22.76156|-82.54747|0
Petit Cetro|Artemisa|22.8|-82.53333|0
Peña|Artemisa|22.91334|-82.49766|0
Peñalver|Artemisa|22.73333|-82.53333|0
Piedad|Artemisa|22.73056|-82.63944|0
Piedra|Artemisa|22.61667|-83.01667|0
Pijirigua|Artemisa|22.79227|-82.81603|0
Pilar|Artemisa|22.82995|-82.75365|0
Pilar|Artemisa|22.84624|-82.7515|0
Piloto|Artemisa|22.66667|-82.98333|0
Pinillos|Artemisa|22.96804|-82.81304|0
Pita|Artemisa|22.81667|-82.51667|0
Pita|Artemisa|22.99364|-82.55416|0
Pita Abajo|Artemisa|22.99167|-82.55893|0
Placencia|Artemisa|22.71667|-83.01667|0
Plan Semilla|Artemisa|22.71854|-82.947|0
Playa Banes|Artemisa|23.03102|-82.64053|0
Playa Baracoa|Artemisa|23.04601|-82.56723|7000
Playa Buena Vista|Artemisa|22.98657|-82.92221|0
Playa Comegatos|Artemisa|22.53101|-82.9603|0
Playa El Morillo|Artemisa|22.9428|-83.31027|0
Playa El Morrillo|Artemisa|22.94212|-83.31084|0
Playa Guajaibón|Artemisa|23.02826|-82.68129|0
Playa La Altura|Artemisa|22.95806|-83.2968|0
Playa Majana|Artemisa|22.6961|-82.77366|0
Playa del Cajío|Artemisa|22.68322|-82.46339|0
Playitas|Artemisa|22.93333|-83.31667|0
Pluma|Artemisa|22.75304|-82.70703|0
Pluma|Artemisa|22.64771|-82.90879|0
Polier|Artemisa|22.84603|-83.06251|0
Polín|Artemisa|22.86333|-82.66275|0
Porvenir|Artemisa|22.73333|-82.5|0
Porvenir|Artemisa|22.73333|-82.48333|0
Potrero Viejo|Artemisa|22.80521|-82.79834|0
Prado|Artemisa|22.86667|-83.3|0
Primero de Enero|Artemisa|22.90762|-82.67526|0
Primero de Enero|Artemisa|22.9072|-82.67537|0
Pueblo Nuevo|Artemisa|22.73729|-82.84647|0
Pueblo Nuevo|Artemisa|22.86606|-83.30806|0
Pueblo Nuevo Ceiba|Artemisa|22.86912|-82.63527|0
Puerta Prieta|Artemisa|22.90021|-83.18217|0
Puerta de la Güira|Artemisa|22.8372|-82.72546|0
Puerto Escondido|Artemisa|22.76667|-83.26667|0
Pulido|Artemisa|22.76988|-82.59385|0
Punta Alegre|Artemisa|22.73333|-82.96667|0
Punta Brava|Artemisa|22.76667|-82.88333|0
Punta de Piedra|Artemisa|22.93095|-83.17217|0
Purgatorio|Artemisa|22.82944|-82.90417|0
Purilimpia|Artemisa|22.83842|-82.71523|0
Pérez|Artemisa|22.81667|-82.53333|0
Quebrada del Yuro|Artemisa|22.78182|-82.91491|0
Quebrada del Yuro|Artemisa|22.94006|-82.50203|0
Quiebra Hacha|Artemisa|22.9717|-82.81825|0
Quintana|Artemisa|22.91389|-83.22972|0
Quintana Abajo|Artemisa|22.97058|-82.6536|0
Quintana Abajo|Artemisa|22.96722|-82.65609|0
Quintanal|Artemisa|22.83|-82.626|0
Quiñones|Artemisa|22.85383|-83.16549|0
Raimundo Chirino|Artemisa|22.78333|-83.18333|0
Ramírez|Artemisa|22.7|-83.15|0
Rancho Azucarero|Artemisa|22.82278|-82.78417|0
Rancho Canelo|Artemisa|22.79353|-83.30568|0
Rancho Grande|Artemisa|22.85658|-82.63312|0
Rancho Jacinto|Artemisa|22.88653|-83.17939|0
Rancho Mar|Artemisa|22.82148|-83.12512|0
Rancho Mar|Artemisa|23.0464|-82.52136|0
Rancho Novia|Artemisa|22.8725|-82.64833|0
Rancho de Ave María|Artemisa|22.88333|-82.81667|0
Rangel|Artemisa|22.75213|-83.18734|0
Rangel|Artemisa|22.75194|-83.18717|0
Rascone|Artemisa|22.8181|-83.19969|0
Raúl Hernández|Artemisa|22.85296|-82.51569|0
Realengo de Puercos Gordos|Artemisa|22.65|-83.13333|0
Recompensa|Artemisa|22.79273|-82.78119|0
Recreo|Artemisa|22.75|-82.53333|0
Refugio|Artemisa|22.78333|-82.55|0
Regina|Artemisa|22.9538|-82.5961|0
Regla|Artemisa|22.8|-82.76667|0
Regosel|Artemisa|22.86142|-83.03781|0
René Arcay (Mosquito)|Artemisa|23.0233|-82.70999|0
Reunión|Artemisa|22.78333|-82.55|0
Reunión|Artemisa|22.78333|-82.53333|0
Revocadero|Artemisa|22.65|-83.08333|0
Reyes|Artemisa|22.83333|-82.53333|0
Rincón Caliente|Artemisa|22.91478|-83.19386|0
Roberto Negrín|Artemisa|23.0354|-82.59047|0
Roberto Nodarse|Artemisa|22.98194|-82.92947|0
Rocoso|Artemisa|22.8|-82.71667|0
Rodríguez Mena|Artemisa|22.74288|-82.81972|0
Rojas|Artemisa|22.94989|-82.95641|0
Rosa Marina|Artemisa|23.00317|-82.55412|0
Rosario|Artemisa|22.86667|-82.65|0
Rosario|Artemisa|22.71667|-83.11667|0
Rosario|Artemisa|22.7694|-82.79139|0
Rosario|Artemisa|22.78975|-82.79591|0
Rubens|Artemisa|22.98756|-82.74573|0
Rueda|Artemisa|22.83658|-82.7406|0
Río Grande|Artemisa|22.74655|-82.81565|0
Río Hondo|Artemisa|22.96611|-82.79586|0
Río Hondo|Artemisa|22.72345|-83.01106|0
Río Hondo|Artemisa|22.8074|-83.06981|0
Sabanilla|Artemisa|22.74739|-83.26763|0
San Agustín|Artemisa|22.95789|-83.01714|0
San Andrés|Artemisa|22.86667|-82.65|0
San Andrés|Artemisa|22.85|-82.5|0
San Andrés|Artemisa|22.8|-82.51667|0
San Andrés|Artemisa|22.86501|-82.90507|0
San Antonio|Artemisa|22.9025|-82.62139|0
San Antonio|Artemisa|22.91667|-82.45|0
San Antonio|Artemisa|22.78333|-82.51667|0
San Antonio|Artemisa|22.75621|-82.80952|0
San Antonio Chiquito|Artemisa|22.78831|-82.81793|0
San Antonio de los Baños|Artemisa|22.889|-82.5059|42724
San Blas|Artemisa|22.86667|-82.55|0
San Blas|Artemisa|22.87049|-83.06949|0
San Blas|Artemisa|22.87056|-83.06964|0
San Carlos|Artemisa|22.76667|-82.96667|0
San Carlos|Artemisa|22.86721|-83.00878|0
San Cayetano|Artemisa|22.96667|-82.55|0
San Cayetano|Artemisa|22.86667|-82.65|0
San Cayetano|Artemisa|22.76667|-82.66667|0
San Cayetano|Artemisa|22.91667|-83.28043|0
San Claudio Uno|Artemisa|22.93137|-82.99782|0
San Cristobal|Artemisa|22.71658|-83.05647|59579
San Cristóbal|Artemisa|22.9|-82.55|0
San Diego de Núñez|Artemisa|22.90399|-83.09722|0
San Diego de Tapia|Artemisa|22.78813|-83.24874|0
San Dionisio|Artemisa|22.78333|-82.91667|0
San Eugenio|Artemisa|22.78333|-82.55|0
San Felipe|Artemisa|23.06933|-82.4918|0
San Felipe|Artemisa|22.93792|-82.81142|0
San Francisco|Artemisa|22.93785|-82.70753|0
San Francisco|Artemisa|22.88333|-82.63333|0
San Francisco|Artemisa|22.81667|-82.55|0
San Francisco|Artemisa|22.73333|-82.93333|0
San Francisco|Artemisa|22.88778|-82.95694|0
San Francisco|Artemisa|22.91667|-82.4|0
San Francisco|Artemisa|23.02147|-82.52884|0
San Francisco|Artemisa|23.02653|-82.51637|0
San Francisco|Artemisa|22.92922|-82.6943|0
San Gabriel|Artemisa|22.93696|-82.66377|0
San Gabriel|Artemisa|22.91934|-83.0668|0
San Idelfonso|Artemisa|22.96667|-82.85|0
San Ignacio|Artemisa|22.9432|-83.11074|0
San Ignacio|Artemisa|22.93639|-82.44306|0
San Ignacio|Artemisa|23.00225|-82.60458|0
San Ignacio|Artemisa|22.95998|-82.89994|0
San Isidro|Artemisa|22.87525|-82.86172|0
San Isidro|Artemisa|22.87541|-82.86192|0
San Jacinto|Artemisa|22.97132|-82.84309|0
San Joaquín|Artemisa|22.90509|-83.30666|0
San José|Artemisa|22.75041|-82.97496|0
San José|Artemisa|22.92868|-82.84025|0
San José|Artemisa|22.93333|-83.3|0
San José|Artemisa|22.91667|-82.58333|0
San José|Artemisa|22.91667|-82.45|0
San José|Artemisa|22.9|-82.8|0
San José|Artemisa|22.88333|-82.61667|0
San José|Artemisa|22.78333|-82.85|0
San José|Artemisa|22.76667|-82.55|0
San José|Artemisa|22.76944|-82.50667|0
San José|Artemisa|22.7|-83.15|0
San José|Artemisa|22.95|-82.68333|0
San José|Artemisa|22.7721|-82.79518|0
San José|Artemisa|22.9952|-82.69258|0
San José del Retiro|Artemisa|23.00222|-82.59488|0
San Juan|Artemisa|22.9459|-82.89648|0
San Juan|Artemisa|22.91667|-82.46667|0
San Juan|Artemisa|22.86667|-82.66667|0
San Juan|Artemisa|22.75415|-82.80616|0
San Juan Bautista|Artemisa|22.93266|-82.80159|0
San Juan Emelina|Artemisa|22.8|-82.61667|0
San Juan de Dios|Artemisa|22.9283|-83.08032|0
San Juan del Norte|Artemisa|22.81283|-82.92144|0
San Justo|Artemisa|22.77562|-82.74843|0
San León|Artemisa|22.77085|-82.75518|0
San Lorenzo|Artemisa|22.81528|-83.08619|0
San Luis|Artemisa|22.86667|-82.65|0
San Luis|Artemisa|22.83333|-82.53333|0
San Luis|Artemisa|22.88539|-82.88917|0
San Marcos|Artemisa|22.85745|-83.37259|0
San Miguel|Artemisa|22.93333|-82.46667|0
San Miguel|Artemisa|22.9|-82.53333|0
San Miguel|Artemisa|22.83333|-82.53333|0
San Miguel|Artemisa|22.77924|-82.99746|0
San Miguel|Artemisa|22.75|-82.5|0
San Miguel|Artemisa|22.71667|-82.48333|0
San Miguel|Artemisa|22.94704|-82.86759|0
San Miguel|Artemisa|22.94895|-82.74639|0
San Miguel|Artemisa|22.82628|-82.9252|0
San Narciso|Artemisa|22.80204|-82.96053|0
San Pablo|Artemisa|22.78888|-83.08939|0
San Paul|Artemisa|22.93345|-82.4573|0
San Pedro|Artemisa|22.7|-83.1|0
San Pedro|Artemisa|22.7|-83.08333|0
San Pedro|Artemisa|22.68333|-83.13333|0
San Pedro|Artemisa|22.98433|-82.68179|0
San Pedro Abajo|Artemisa|22.95957|-82.47971|0
San Pedro Arriba|Artemisa|22.94959|-82.4924|0
San Rafael|Artemisa|22.88333|-82.66667|0
San Rafael|Artemisa|22.74226|-82.52299|0
San Rafael|Artemisa|22.75372|-82.83009|0
San Ramón|Artemisa|22.79797|-83.04598|0
San Ramón|Artemisa|22.97397|-82.74553|0
San Ramón de Aguas Claras|Artemisa|22.81484|-83.02151|0
San Roque|Artemisa|22.75108|-82.58284|0
San Roque|Artemisa|22.89082|-82.83548|0
San Sebastián|Artemisa|22.94085|-82.91881|0
San Termo|Artemisa|23.00077|-82.54524|0
San Tranquilino|Artemisa|22.91185|-82.55157|0
San Vicente|Artemisa|22.73361|-82.6125|0
San Vicente|Artemisa|22.8356|-82.88688|0
San Vicente|Artemisa|22.76425|-83.06532|0
Santa Agustina|Artemisa|22.89779|-83.02335|0
Santa Ana|Artemisa|22.98333|-82.5|0
Santa Ana|Artemisa|22.78135|-82.75051|0
Santa Ana|Artemisa|22.71667|-83.13333|0
Santa Ana|Artemisa|22.66878|-82.99054|0
Santa Ana|Artemisa|22.735|-82.85986|0
Santa Ana|Artemisa|22.67058|-83.09524|0
Santa Ana|Artemisa|22.78657|-82.99117|0
Santa Bárbara|Artemisa|22.7|-83.08333|0
Santa Bárbara|Artemisa|23.01836|-82.72498|0
Santa Catalina|Artemisa|23.0|-82.66667|0
Santa Clara|Artemisa|22.76815|-82.79814|0
Santa Cruz de los Pinos|Artemisa|22.6827|-83.12235|0
Santa Edita|Artemisa|23.04737|-82.5554|0
Santa Hortensia|Artemisa|22.9|-82.46667|0
Santa Isabel|Artemisa|22.91667|-82.45|0
Santa Isabel|Artemisa|22.96827|-82.87767|0
Santa Marta|Artemisa|22.97083|-82.61472|0
Santa María|Artemisa|22.76527|-82.80047|0
Santa María|Artemisa|22.81829|-82.93199|0
Santa Natalia|Artemisa|22.91876|-82.71446|0
Santa Rita|Artemisa|22.9|-82.58333|0
Santa Rita|Artemisa|22.9|-82.46667|0
Santa Rita|Artemisa|22.88528|-82.7125|0
Santa Rita|Artemisa|22.80643|-82.73866|0
Santa Rosa|Artemisa|22.91667|-82.61667|0
Santa Rosa|Artemisa|22.88333|-82.5|0
Santa Rosa|Artemisa|22.8|-82.51667|0
Santa Rosa|Artemisa|22.86466|-83.04113|0
Santa Rosa del Aguacate|Artemisa|22.86667|-82.56667|0
Santa Rosalía|Artemisa|22.84527|-82.90242|0
Santa Susana|Artemisa|22.8|-82.48333|0
Santa Teresa|Artemisa|22.66841|-83.16215|0
Santa Teresa|Artemisa|22.81442|-82.89703|0
Santa Teresa|Artemisa|22.74152|-82.82906|0
Santiago|Artemisa|22.93786|-83.05387|0
Santo Cristo|Artemisa|22.83214|-82.84732|0
Santo Cristo|Artemisa|22.84053|-82.83639|0
Santo Domingo|Artemisa|22.76667|-82.75|0
Santo Domingo|Artemisa|22.89043|-82.98928|0
Santo Lugones|Artemisa|22.76118|-82.43237|0
Santo Tomás|Artemisa|22.85|-82.61667|0
Santo Tomás|Artemisa|22.98333|-82.81667|0
Santo Tomás|Artemisa|22.92749|-82.93603|0
Santísima Trinidad|Artemisa|22.70514|-83.17301|0
Serrano|Artemisa|22.7183|-82.96169|0
Silo|Artemisa|22.73056|-82.87444|0
Silvio Caro|Artemisa|22.96937|-82.9645|0
Silvio Caro|Artemisa|22.96909|-82.96566|0
Simeona|Artemisa|22.7|-83.16667|0
Simpatía|Artemisa|22.78472|-82.71778|0
Sin Nombre|Artemisa|22.73333|-82.85|0
Sin Nombre|Artemisa|22.92378|-82.97671|0
Sitio Perdido|Artemisa|22.77756|-82.81555|0
Sitio Pérez|Artemisa|22.76667|-83.0|0
Sitio Rivero|Artemisa|22.76616|-83.01589|0
Socorro|Artemisa|22.95|-82.5|0
Soler|Artemisa|22.81667|-82.53333|0
Solís|Artemisa|22.9|-82.78333|0
Soroa|Artemisa|22.79837|-83.01253|7205
Suracho|Artemisa|23.00786|-82.5534|0
Suárez|Artemisa|22.88333|-82.83333|0
Tabla de Agua|Artemisa|23.02486|-82.67408|0
Tabla de Agua|Artemisa|23.02538|-82.67516|0
Tacanera|Artemisa|22.92234|-82.68505|0
Taco-Taco|Artemisa|22.66463|-83.12435|0
Tamaulipas|Artemisa|22.74061|-82.45026|0
Tapia|Artemisa|23.00115|-82.80039|0
Tareco|Artemisa|22.93333|-82.5|0
Tienda Negrín|Artemisa|22.95|-82.48333|0
Tienda del Pirata|Artemisa|22.76667|-82.6|0
Timbao|Artemisa|22.97346|-82.86599|0
Tinaja|Artemisa|22.99815|-82.80171|0
Toronto|Artemisa|22.78333|-82.5|0
Torres|Artemisa|22.85|-82.51667|0
Toscano|Artemisa|22.77083|-82.75472|0
Travesura|Artemisa|22.91991|-82.70259|0
Tres Palmas|Artemisa|22.87627|-83.26083|0
Trevejo|Artemisa|22.75|-82.76667|0
Trinidad|Artemisa|22.78973|-82.8113|0
Trinidad|Artemisa|22.80139|-82.76969|0
Tuhoro|Artemisa|23.06048|-82.51289|0
Tumba Cuatro|Artemisa|22.88712|-82.61117|0
Títere|Artemisa|22.73333|-82.6|0
Valdés|Artemisa|22.88287|-83.01579|0
Valdés|Artemisa|22.88243|-83.01607|0
Valdés Herrera|Artemisa|22.92073|-82.69849|0
Valenciano|Artemisa|23.03641|-82.60191|0
Valiente|Artemisa|22.86917|-82.70536|0
Vargas|Artemisa|22.85|-82.58333|0
Vega|Artemisa|22.8|-82.51667|0
Verasalud|Artemisa|22.79143|-82.79937|0
Verde Sol|Artemisa|22.91153|-82.62028|0
Vereda Nueva|Artemisa|22.8975|-82.5951|0
Viera|Artemisa|22.95|-82.6|0
Villa|Artemisa|22.7|-83.13333|0
Villa Alegre|Artemisa|22.94861|-82.96139|0
Villa Feliz|Artemisa|22.74994|-83.04649|0
Villegas|Artemisa|22.9|-82.73333|0
Villena|Artemisa|22.8|-82.63333|0
Vista Hermosa|Artemisa|22.88758|-83.26536|0
Vivó|Artemisa|22.76667|-82.93333|0
Xenes|Artemisa|22.81899|-82.49357|0
Yamilé|Artemisa|22.7717|-82.79458|0
Yucayo|Artemisa|22.63089|-83.14502|0
Zaporte|Artemisa|22.84814|-82.69563|0
Zayas|Artemisa|22.81869|-82.79452|0
Zayas|Artemisa|22.95022|-82.75221|0
Abelardo|Camagüey|21.43333|-77.01667|0
Acueducto|Camagüey|21.57524|-77.99498|0
Adela|Camagüey|21.78498|-78.27697|0
Agramonte|Camagüey|20.9|-77.91667|0
Agramonte|Camagüey|21.17767|-77.60939|0
Agua|Camagüey|21.7|-77.53333|0
Aguacate|Camagüey|21.8685|-78.1281|0
Aguacatico|Camagüey|21.88333|-78.15|0
Aguilar|Camagüey|21.0254|-78.07192|0
Aida|Camagüey|21.68333|-77.51667|0
Alambique|Camagüey|21.00368|-77.94282|0
Alambre de Púas|Camagüey|21.53194|-77.29665|0
Albaiza|Camagüey|21.42984|-77.84402|0
Alberto Becerra|Camagüey|21.44761|-78.14974|0
Alegría|Camagüey|21.88413|-78.18329|0
Alegría|Camagüey|21.88427|-78.18333|0
Alegrías del Sur|Camagüey|21.88074|-78.20308|0
Algarrobo|Camagüey|21.4689|-78.07465|0
Algodonera|Camagüey|21.42753|-77.83689|0
Aljibita|Camagüey|21.61646|-77.77822|0
Altagracia|Camagüey|21.44364|-77.74993|0
Altamira|Camagüey|21.23902|-78.36717|0
Alto Cedro|Camagüey|21.61633|-78.26089|0
Alturas del San Juan|Camagüey|21.5|-78.2|0
Alvarado|Camagüey|21.83845|-77.95574|0
Amansa Guapos|Camagüey|21.28333|-78.21667|0
Amelia|Camagüey|21.38167|-78.22389|0
Amigos del Mar|Camagüey|21.53981|-77.02883|0
Anguila|Camagüey|21.65|-77.56667|0
Anoncillo|Camagüey|21.03333|-77.35|0
Antiguo Berrocal|Camagüey|20.96667|-77.35|0
Antonio Suárez Dominguez|Camagüey|21.45655|-77.69745|0
Antón|Camagüey|21.15506|-78.11525|0
Antón|Camagüey|21.40434|-77.67366|0
Arenera|Camagüey|21.41069|-77.29221|0
Armas|Camagüey|21.83333|-78.1|0
Arredondo|Camagüey|21.05|-78.2|0
Arroyo Blanco|Camagüey|20.90172|-77.80667|0
Arroyo Blanco|Camagüey|20.90095|-77.80755|0
Arroyo Blanco|Camagüey|21.2099|-77.90367|0
Arroyo Hondo|Camagüey|21.35|-77.8|0
Arroyo Hondo|Camagüey|21.01667|-77.73333|0
Arroyo Prieto|Camagüey|21.43885|-77.75796|0
Arroyón|Camagüey|21.42944|-77.81875|0
Arturo Puig|Camagüey|21.47546|-77.62912|0
Aróstegui|Camagüey|21.84524|-77.94534|0
Asilo Juan|Camagüey|21.61667|-77.45|0
Asorandia|Camagüey|21.66998|-78.34722|0
Ave María|Camagüey|21.51667|-77.68333|0
Balastera|Camagüey|21.33333|-77.83333|0
Banao|Camagüey|21.6415|-77.88638|0
Barreto|Camagüey|21.47017|-77.51792|0
Barrueto|Camagüey|21.07832|-77.58574|0
Batalla de Guisa|Camagüey|21.1551|-77.78639|0
Batalla de Santa Clara|Camagüey|21.2905|-77.57584|0
Batalla de las Guásimas|Camagüey|21.09096|-78.1046|0
Baños|Camagüey|21.38829|-78.38633|0
Becerra|Camagüey|20.79986|-77.86392|0
Belén Nuevo|Camagüey|20.99734|-77.70179|0
Bijalito Carretera|Camagüey|20.78766|-77.97342|0
Blanco Castillo|Camagüey|21.12389|-78.38722|0
Blanquizal|Camagüey|21.03333|-77.3|0
Blanquizal|Camagüey|21.05275|-78.20046|0
Blas|Camagüey|21.48333|-78.11667|0
Blas González|Camagüey|20.774|-77.87781|0
Borges|Camagüey|21.53333|-77.73333|0
Boston|Camagüey|21.7|-77.68333|0
Botones|Camagüey|21.26039|-77.96952|0
Brac|Camagüey|21.26667|-78.21667|0
Brianda|Camagüey|21.24472|-78.32639|0
Brigada Sesenta y Ocho|Camagüey|20.96236|-77.92213|0
Brödermann|Camagüey|21.81667|-77.91667|0
Buena Esperanza|Camagüey|21.48735|-77.66369|0
Buena Vista|Camagüey|20.97523|-77.90002|0
Buenaventura|Camagüey|21.03333|-78.21667|0
Buenaventura|Camagüey|21.00285|-78.07181|0
Bueno|Camagüey|21.18333|-77.41667|0
Bárbara|Camagüey|21.75918|-78.13747|0
Cabeza de Vaca|Camagüey|21.48284|-77.94173|0
Cacaotal|Camagüey|21.04271|-77.79874|0
Cacocum|Camagüey|21.45314|-77.78454|0
Cafetal|Camagüey|21.61566|-77.66945|0
Caidije|Camagüey|21.60355|-77.65225|0
California|Camagüey|21.58508|-77.50724|0
California|Camagüey|21.37064|-77.42406|0
Camagüey|Camagüey|21.38083|-77.91694|347562
Camagüey (Extremo Occidental de la Ciudad)|Camagüey|21.39139|-77.96444|0
Camalote|Camagüey|21.37118|-77.13989|0
Camalote|Camagüey|21.37116|-77.13913|0
Cambute|Camagüey|20.75468|-77.99237|0
Camilo Cienfuegos|Camagüey|21.30241|-77.50948|0
Canabo|Camagüey|20.98333|-77.91667|0
Canasí|Camagüey|21.7|-77.7|0
Caobilla|Camagüey|21.53005|-78.02396|0
Caonao|Camagüey|21.63333|-78.13333|0
Caonao|Camagüey|21.61667|-78.15|0
Caonao|Camagüey|21.86861|-78.14555|0
Caonao|Camagüey|21.5075|-77.98361|0
Capitán|Camagüey|21.25282|-78.27273|0
Caraballo|Camagüey|21.92512|-78.08978|0
Caracuna|Camagüey|21.31374|-77.63394|0
Carballo|Camagüey|21.75|-77.73333|0
Cardoso|Camagüey|21.92062|-78.17647|0
Carlos Manuel de Céspedes|Camagüey|21.57591|-78.28263|0
Carlos Marx|Camagüey|21.56334|-77.46533|0
Carmelina|Camagüey|21.65504|-78.33911|0
Carmelina|Camagüey|21.18814|-78.17731|0
Carmenates|Camagüey|21.18333|-77.58333|0
Carolina|Camagüey|20.9|-77.73333|0
Carrasco|Camagüey|20.99168|-77.74257|0
Carrasco|Camagüey|20.99722|-77.74861|0
Carvajal|Camagüey|21.16582|-77.18804|0
Casa Grande|Camagüey|21.06667|-77.73333|0
Casa Vieja|Camagüey|21.35278|-78.36889|0
Cascorro|Camagüey|21.19426|-77.4535|0
Castelar|Camagüey|21.23293|-78.29914|0
Castellano|Camagüey|21.25949|-77.50079|0
Castellanos|Camagüey|21.01667|-77.68333|0
Castillo|Camagüey|21.27583|-77.90556|0
Castillo|Camagüey|21.5799|-78.31616|0
Casualidad|Camagüey|21.60799|-77.74613|0
Catorce de Junio|Camagüey|21.02618|-77.93243|0
Cayo Bonito|Camagüey|21.435|-78.105|0
Cayo Confite|Camagüey|21.32348|-77.17275|0
Cayo Macho|Camagüey|21.48222|-78.36056|0
Cayo Toro|Camagüey|21.52079|-78.54923|0
Cayo del Medio|Camagüey|21.5018|-77.60121|0
Caña Amarilla|Camagüey|21.6779|-77.57746|0
Cañada de la Palma|Camagüey|21.33333|-77.48333|0
Ceiba|Camagüey|21.23333|-77.75|0
Chafarina|Camagüey|21.63106|-77.5663|0
Charles Morrell|Camagüey|21.48876|-77.84636|0
Ciego Dos|Camagüey|21.09986|-78.04729|0
Ciego Habana|Camagüey|21.59108|-77.49722|0
Ciego Uno|Camagüey|21.10387|-78.03023|0
Ciego de Potrero|Camagüey|21.16667|-78.28333|0
Ciudad Perdida|Camagüey|21.12438|-78.38965|0
Clotilde|Camagüey|21.21667|-77.71667|0
Cochiquera|Camagüey|21.46833|-78.41951|0
Colina|Camagüey|21.88903|-78.15587|0
Colonia|Camagüey|20.81667|-77.86667|0
Colonia Mijial|Camagüey|21.92922|-78.09464|0
Columbia|Camagüey|21.75|-77.55|0
Concentrado|Camagüey|21.58119|-77.47044|0
Concordia|Camagüey|21.10506|-78.10092|0
Concordia|Camagüey|21.10528|-78.10056|0
Conquista|Camagüey|21.38047|-78.22341|0
Constancia|Camagüey|21.7|-77.51667|0
Contramaestre|Camagüey|21.16764|-77.91658|0
Conuco Batista|Camagüey|21.91667|-78.05|0
Cordero|Camagüey|21.64048|-77.72593|0
Coto de Caza|Camagüey|21.01093|-77.73794|0
Cromo|Camagüey|21.43373|-77.80868|0
Crucero El Jobo|Camagüey|21.1|-77.43333|0
Crucero Las Margaritas|Camagüey|21.51062|-78.18599|0
Crucero de Aguacate|Camagüey|21.62222|-78.28194|0
Crucero de Céspedes|Camagüey|21.5995|-78.25506|0
Crucero de Piedrecitas|Camagüey|21.63854|-78.31514|0
Cuadrado de Álvaro Reinoso|Camagüey|21.39556|-77.17111|0
Cuatro Caballerias|Camagüey|21.30901|-77.5634|0
Cuatro Caminos|Camagüey|21.58167|-77.77917|0
Cuatro Caminos|Camagüey|21.062|-77.46895|0
Cuatro Caminos|Camagüey|21.40778|-78.18556|0
Cuatro Caminos|Camagüey|21.07774|-77.7465|0
Cuatro Compañeros|Camagüey|20.97645|-78.06098|0
Cuatro Esquinas|Camagüey|21.02723|-78.00104|0
Cuba Libre|Camagüey|21.23333|-77.53333|0
Cubanacán|Camagüey|21.17589|-77.79283|0
Cubita Maduro|Camagüey|21.72835|-77.85613|0
Cubitas|Camagüey|21.71073|-77.76078|0
Cubitas Campo Alegre|Camagüey|21.65222|-77.79917|0
Cubitas Los Vaqueros|Camagüey|21.60886|-77.75819|0
Cubitas Santa Rosa|Camagüey|21.7665|-77.73859|0
Cupertina Adentro|Camagüey|20.87991|-77.93626|0
Curajaya|Camagüey|20.91663|-78.00611|0
Curalaya|Camagüey|20.96447|-77.97038|0
Cándido González|Camagüey|20.81346|-78.01715|0
Cándido González|Camagüey|21.09418|-78.15203|0
Córdova|Camagüey|21.10634|-77.56536|0
Dagamal|Camagüey|21.10944|-77.73056|0
Delia|Camagüey|21.56194|-78.38528|0
Delicas|Camagüey|21.65|-77.53333|0
Delicia|Camagüey|21.75501|-78.27502|0""",
        """Delicia|Camagüey|21.74769|-78.27635|0
Delicias|Camagüey|21.66667|-78.36667|0
Delio|Camagüey|21.05|-77.36667|0
Demajagua|Camagüey|20.9|-77.85|0
Dolores|Camagüey|21.83732|-78.1057|0
Dolores|Camagüey|21.58667|-78.33611|0
Dolores|Camagüey|21.83743|-78.10572|0
Don Eduardo|Camagüey|21.66044|-78.36554|0
Don Manuel|Camagüey|21.61103|-77.63998|0
Donato|Camagüey|21.81709|-78.06007|0
Dos Hermanas|Camagüey|21.49342|-78.27551|0
Dos Rosas|Camagüey|21.49458|-78.23007|0
Dos Ríos|Camagüey|20.8356|-78.10688|0
Eden|Camagüey|21.40309|-77.91511|0
El Aguacate|Camagüey|21.09434|-77.49091|0
El Alambique|Camagüey|21.4|-77.88333|0
El Alambique|Camagüey|21.00281|-77.94158|0
El Alazán|Camagüey|21.0995|-78.31047|0
El Asalto|Camagüey|21.11667|-77.56667|0
El Bijabo|Camagüey|21.34162|-77.78111|0
El Brazo|Camagüey|21.06298|-78.02799|0
El Brazo|Camagüey|21.05077|-77.98937|0
El Brujo|Camagüey|21.43333|-77.35|0
El Cafetal|Camagüey|21.33333|-77.73333|0
El Cafetal|Camagüey|21.38646|-77.29492|0
El Caimito|Camagüey|21.22756|-77.28556|0
El Caimito|Camagüey|21.21145|-78.06768|0
El Camagüey|Camagüey|21.44697|-77.77224|0
El Camalote|Camagüey|21.27837|-77.69115|0
El Caney|Camagüey|21.3|-78.48333|4597
El Carmen|Camagüey|21.93333|-78.16667|0
El Carmen|Camagüey|21.55958|-77.49188|0
El Carmen|Camagüey|21.38975|-78.489|0
El Carmen|Camagüey|21.42745|-77.13787|0
El Carmen|Camagüey|20.86183|-78.11218|0
El Carmen|Camagüey|20.86221|-78.11297|0
El Carmen|Camagüey|21.42782|-77.13873|0
El Cebadero|Camagüey|21.68352|-77.62102|0
El Cenizo|Camagüey|21.20649|-78.42802|0
El Cercado|Camagüey|21.57242|-77.73007|0
El Cerrajón|Camagüey|21.25|-77.4|0
El Chalén|Camagüey|21.47092|-77.41041|0
El Chorrillo|Camagüey|21.0047|-77.67536|0
El Chorro|Camagüey|21.24873|-78.38699|0
El Ciego|Camagüey|21.4|-77.43333|0
El Ciego|Camagüey|21.18333|-78.28333|0
El Ciego|Camagüey|21.06074|-77.79778|0
El Ciego de San Antonio|Camagüey|21.11667|-77.26667|0
El Cocal|Camagüey|21.83333|-77.96667|0
El Colorado|Camagüey|21.62222|-77.67283|0
El Congo|Camagüey|21.16436|-78.39658|0
El Congreso|Camagüey|21.52499|-77.59278|0
El Coral|Camagüey|21.38159|-78.15516|0
El Corojito|Camagüey|20.98832|-78.15186|0
El Corojo|Camagüey|21.35|-77.86667|0
El Corojo|Camagüey|21.59634|-77.82122|0
El Corojo|Camagüey|21.49002|-78.41757|0
El Corolo|Camagüey|20.9906|-78.01838|0
El Cristo|Camagüey|20.86043|-78.07701|0
El Cruzerode|Camagüey|21.56667|-78.41667|0
El Cultivo|Camagüey|21.39571|-77.19887|0
El Cuncuní|Camagüey|20.98503|-77.69518|0
El Delirio|Camagüey|20.97922|-77.77959|0
El Descanso|Camagüey|21.45|-77.95|0
El Desengaño|Camagüey|21.45|-77.48333|0
El Desengaño|Camagüey|21.39868|-77.21486|0
El Despojo|Camagüey|21.25|-78.28333|0
El Diluvio|Camagüey|21.53333|-77.31667|0
El Dos de Cadena|Camagüey|20.78983|-77.94983|0
El Dos de San Antonio|Camagüey|21.58361|-78.4125|0
El Dos de Santiago Pérez|Camagüey|21.67021|-78.31154|0
El Díque|Camagüey|21.28803|-78.30279|0
El Ecuador|Camagüey|21.11667|-77.78333|0
El Ejemplo|Camagüey|21.8|-77.81667|0
El Entronque|Camagüey|21.10135|-77.59299|0
El Estorbo|Camagüey|21.28942|-78.37522|0
El Estribo|Camagüey|21.1|-77.8|0
El Francés|Camagüey|20.75943|-77.97951|0
El Gordo|Camagüey|21.46667|-77.61667|0
El Guano|Camagüey|21.50694|-77.94694|0
El Guao|Camagüey|21.24316|-77.29049|0
El Guasimal|Camagüey|21.52497|-78.46129|0
El Guasimal|Camagüey|21.26667|-78.15|0
El Guasimal|Camagüey|21.29613|-78.13484|0
El Guayabal|Camagüey|20.85|-77.88333|0
El Guayabo|Camagüey|21.26869|-77.7519|0
El Guayo|Camagüey|21.22981|-77.29983|0
El Horcón|Camagüey|21.16667|-77.71667|0
El Indio|Camagüey|21.16778|-77.44556|0
El Ingenito|Camagüey|21.06667|-77.33333|0
El Jagual|Camagüey|21.09079|-77.30269|0
El Jagüey|Camagüey|21.17131|-78.26245|0
El Jardín|Camagüey|21.36667|-77.93333|0
El Jardín|Camagüey|21.65|-77.7|0
El Jardín|Camagüey|21.76667|-78.05|0
El Jardín|Camagüey|20.88208|-77.92926|0
El Jato|Camagüey|21.65572|-77.3476|0
El Jiquí|Camagüey|21.31904|-77.32026|0
El Jobo|Camagüey|21.83333|-78.13333|0
El Jobo|Camagüey|21.29222|-78.32688|0
El Jobo|Camagüey|21.1135|-77.68775|0
El Junco|Camagüey|21.16731|-78.30795|0
El León|Camagüey|21.4419|-78.0141|0
El Limonar|Camagüey|21.05828|-77.74662|0
El Majagual|Camagüey|21.19576|-77.78831|0
El Malecón|Camagüey|21.33825|-77.8906|0
El Mango|Camagüey|21.38715|-77.14911|0
El Manguito|Camagüey|21.48278|-78.43|0
El Mije|Camagüey|21.37129|-77.12015|0
El Millo|Camagüey|20.91667|-77.7|0
El Muerto|Camagüey|21.28333|-78.21667|0
El Naranjal|Camagüey|21.1347|-77.13562|0
El Negro|Camagüey|21.50064|-78.26832|0
El Noventa|Camagüey|21.57736|-77.60705|0
El Olimpo|Camagüey|20.79485|-78.06767|0
El Palmar|Camagüey|21.25|-77.9|0
El Paraíso|Camagüey|21.5|-78.16667|0
El Perú|Camagüey|21.45833|-78.27028|0
El Peñón|Camagüey|21.37861|-77.79444|0
El Pilar|Camagüey|20.8|-77.86667|0
El Pilar|Camagüey|21.0328|-77.7425|0
El Porrente|Camagüey|21.13333|-78.06667|0
El Porvenir|Camagüey|21.23406|-77.60751|0
El Porvenir|Camagüey|20.96482|-77.88486|0
El Porvenir|Camagüey|21.03925|-77.6088|0
El Potrero|Camagüey|21.2|-78.31667|0
El Prado|Camagüey|20.76121|-77.9065|0
El Progreso|Camagüey|21.45817|-78.23883|0
El Próximo|Camagüey|21.42333|-77.85472|0
El Quemado|Camagüey|21.4|-77.48333|0
El Quirch|Camagüey|21.68033|-78.31059|0
El Ramal|Camagüey|21.35574|-78.276|0
El Ramón|Camagüey|21.0587|-78.03529|0
El Ramón|Camagüey|21.23063|-77.40788|0
El Ramón|Camagüey|21.05996|-78.03503|0
El Recreo|Camagüey|20.87046|-77.93689|0
El Redentor|Camagüey|21.05|-78.15|0
El Resguardo|Camagüey|21.8|-77.8|0
El Retiro|Camagüey|21.44523|-77.59823|0
El Rincón|Camagüey|21.07598|-78.10224|0
El Rincón|Camagüey|20.9767|-78.07363|0
El Rincón|Camagüey|21.19757|-77.71146|0
El Romerillar|Camagüey|21.69018|-77.80149|0
El Rosario|Camagüey|21.4|-77.48333|0
El Rosario|Camagüey|21.13333|-77.33333|0
El Rosario|Camagüey|21.2|-77.46667|0
El Rosario|Camagüey|21.71882|-78.22101|0
El Rubí|Camagüey|21.40884|-77.15614|0
El Salaíto|Camagüey|20.85|-78.06667|0
El Sao|Camagüey|20.83112|-77.83706|0
El Sao|Camagüey|21.39586|-77.37965|0
El Seis|Camagüey|21.35118|-78.3566|0
El Tamarindo|Camagüey|21.23012|-77.5879|0
El Tamarindo|Camagüey|21.22975|-77.58788|0
El Tejar|Camagüey|20.88149|-77.95367|0
El Trece|Camagüey|21.34234|-78.42337|0
El Tres|Camagüey|21.23886|-77.6825|0
El Triunfo|Camagüey|21.02491|-78.09245|0
El Triángulo|Camagüey|21.67346|-78.27278|0
El Uno|Camagüey|21.22395|-77.90548|0
El Uno de San Antonio|Camagüey|21.59753|-78.41467|0
El Uno de Santiago Pérez|Camagüey|21.65712|-78.31393|0
El Veinte y Cuatro|Camagüey|21.61133|-77.6404|0
El Veintisiete|Camagüey|21.47653|-77.68298|0
El Yabunal|Camagüey|21.05|-78.21667|0
El Yamagual|Camagüey|21.3|-77.3|0
El Zanjón|Camagüey|21.21339|-77.57381|0
El Ángel Nuevo|Camagüey|21.42502|-78.23877|0
El Ángel Viejo|Camagüey|21.39852|-78.25568|0
Entrada Uno Catorce|Camagüey|21.72917|-78.25556|0
Entre Ríos|Camagüey|21.44129|-77.64866|0
Entronque Lugareño|Camagüey|21.44018|-77.47856|0
Entroque Palmarito|Camagüey|21.32581|-78.19842|0
Escobar|Camagüey|21.54861|-78.31028|0
Esmeralda|Camagüey|21.85207|-78.11694|20274
Estero del Vicioso|Camagüey|21.88333|-77.9|0
Estrella|Camagüey|21.5867|-78.31632|0
Estropajo|Camagüey|21.35588|-77.43442|0
Eugenia|Camagüey|21.13333|-77.43333|0
Eugenia Dos|Camagüey|21.23953|-77.74847|0
Fabal|Camagüey|21.90962|-78.04238|0
Falla Tres|Camagüey|21.25639|-77.0975|0
Fela Dos|Camagüey|21.23182|-78.15224|0
Fela Tres|Camagüey|21.22729|-78.1528|0
Finca Florida Santa Rosa|Camagüey|21.4792|-78.01819|0
Flor de Cuba|Camagüey|21.8|-77.81667|0
Flor de Mayo|Camagüey|20.97612|-77.91364|0
Florida|Camagüey|21.5264|-78.22553|63007
Fomento|Camagüey|21.47275|-77.47747|0
Fomento|Camagüey|21.47218|-77.47761|0
Forestal|Camagüey|20.94969|-78.05402|0
Freyre|Camagüey|21.74583|-77.90889|0
Fundo de Bayatabo|Camagüey|21.472|-77.60152|0
Galbis|Camagüey|21.10939|-77.20713|0
Galán|Camagüey|21.91201|-78.23268|0
Generoso|Camagüey|20.81446|-77.96302|0
Gonzalo de Quesada|Camagüey|20.75766|-78.01107|0
González|Camagüey|21.75|-77.96667|0
González|Camagüey|20.9|-77.7|0
Gracias a Dios|Camagüey|21.28333|-77.23333|0
Gregorio López|Camagüey|21.42136|-77.53375|0
Guaicanamar|Camagüey|20.91141|-77.91862|0
Guaicanamar|Camagüey|20.9732|-77.90589|0
Guana Alto Uno|Camagüey|21.10611|-78.15556|0
Guanabana|Camagüey|21.67909|-78.32425|0
Guanabaquilla|Camagüey|21.34322|-77.85835|0
Guanaja Embarcadero|Camagüey|21.8043|-77.74903|0
Guanal|Camagüey|21.63724|-78.17252|0
Guanamaca|Camagüey|21.84471|-77.94447|0
Guaney|Camagüey|22.0038|-78.06294|0
Guano Alto|Camagüey|21.10546|-78.15592|0
Guanábana|Camagüey|21.33333|-77.71667|0
Guasimal|Camagüey|21.69083|-78.36975|0
Guasimal|Camagüey|20.9742|-78.04845|0
Guayabal|Camagüey|21.87422|-78.06129|0
Guayabito|Camagüey|21.1977|-78.11223|0
Guerrillero|Camagüey|21.43701|-77.50909|0
Guillermón|Camagüey|21.86983|-78.08252|0
Guitilio|Camagüey|21.36667|-78.1|0
Gurugú|Camagüey|21.60198|-77.46748|0
Guáimaro|Camagüey|21.05383|-77.3494|39358
Génova|Camagüey|21.1018|-77.70564|0
Habana|Camagüey|21.4866|-77.66345|0
Haití|Camagüey|20.76263|-77.85928|0
Haití|Camagüey|21.76739|-78.09525|0
Hasta la Victoria|Camagüey|21.83445|-77.95132|0
Hato Potrero|Camagüey|21.03784|-77.92572|0
Hato Potrero|Camagüey|21.03782|-77.92509|0
Hatuey|Camagüey|21.18823|-77.54421|0
Heredia|Camagüey|21.5755|-77.997|0
Hermanos Fernández|Camagüey|21.93333|-77.98333|0
Homobono|Camagüey|21.1|-77.71667|0
Hornos|Camagüey|21.45167|-77.01889|0
Hortensia|Camagüey|21.5066|-77.94834|0
Ignacio|Camagüey|21.27447|-77.7377|0
Ileana|Camagüey|21.73333|-78.21667|0
Imán|Camagüey|21.39557|-77.9499|0
Imías|Camagüey|21.72707|-77.75041|0
Indaya|Camagüey|21.43254|-77.9244|0
Indio Hatuey|Camagüey|21.69219|-77.60198|0
Ingenio Chiquito|Camagüey|21.31596|-77.83113|0
Ingenio Viejo|Camagüey|21.41076|-78.02141|0
Isabel Hortensia|Camagüey|21.3607|-77.96118|0
Itabo|Camagüey|21.45|-77.5|0
Jacksonville|Camagüey|20.78581|-77.88802|0
Jagua Cuatro|Camagüey|20.92596|-77.91896|0
Jagua Dos|Camagüey|20.91799|-77.92446|0
Jagua Tres|Camagüey|20.91129|-77.91758|0
Jagualito|Camagüey|21.15|-77.13333|0
Jagualito|Camagüey|21.13333|-77.16667|0
Jaguar|Camagüey|21.13899|-77.16805|0
Jagüey|Camagüey|21.62877|-77.57792|0
Jagüey Dos|Camagüey|21.14083|-78.29583|0
Jagüey Nuevo|Camagüey|21.63333|-77.58333|0
Jaricó|Camagüey|21.05|-77.61667|0
Jaronú|Camagüey|21.82756|-77.95494|0
Javier de la Vega|Camagüey|21.03924|-77.34509|0
Jayama|Camagüey|21.36416|-77.88758|0
Jesús María|Camagüey|21.35085|-78.36016|0
Jesús María|Camagüey|21.1912|-77.93375|0
Jicotea|Camagüey|21.57439|-77.63567|0
Jicotea|Camagüey|21.03861|-77.60944|0
Jimaguayú|Camagüey|21.24194|-77.82574|21169
Jimirú|Camagüey|21.08126|-77.89987|0
Jiquí|Camagüey|21.81164|-78.01935|0
Joaquín de Agüero|Camagüey|21.27469|-77.31997|0
Jobabo|Camagüey|20.95606|-77.87532|0
José Antonio Echeverria|Camagüey|21.46789|-77.70686|0
José Oquendo|Camagüey|20.76667|-77.91667|0
Juan Manuel Márquez|Camagüey|21.62186|-78.36453|0
Juan Pedro Carbó Serviá|Camagüey|21.52777|-77.33669|0
Juan Sánchez|Camagüey|21.28833|-77.31806|0
Juanito Garcell|Camagüey|21.37935|-77.16745|0
Jucaral|Camagüey|21.93333|-78.16667|0
Jucaral|Camagüey|21.35116|-77.38401|0
Julia|Camagüey|21.6|-77.5|0
Julia Norte|Camagüey|21.21111|-78.17222|0
Julia Sur|Camagüey|21.23372|-78.17928|0
Juruquey|Camagüey|21.41871|-77.9279|0
Kilómetro Veintiuno|Camagüey|20.99675|-77.50243|0
La Africana|Camagüey|21.4|-77.9|0
La Alianza|Camagüey|21.4521|-77.5503|0
La Alina|Camagüey|21.52767|-78.53877|0
La Amalia|Camagüey|21.51511|-77.31967|0
La Amelia|Camagüey|21.37912|-77.20717|0
La América|Camagüey|21.03333|-78.01667|0
La América|Camagüey|21.53982|-77.71127|0
La Angelina|Camagüey|21.12977|-77.21532|0
La Antigua|Camagüey|21.17741|-78.26559|0
La Araucana|Camagüey|21.19392|-77.57114|0
La Atalaya|Camagüey|21.28275|-77.80923|0
La Atolladosa|Camagüey|20.965|-77.74472|0
La Aurora|Camagüey|21.28333|-77.56667|0
La Aurora|Camagüey|21.21555|-77.71792|0
La Baria|Camagüey|21.19706|-77.53857|0
La Baría|Camagüey|20.89251|-77.83402|0
La Bayamesa|Camagüey|21.05094|-77.67501|0
La Bermeja|Camagüey|21.50068|-77.68263|0
La Bermeja|Camagüey|21.32479|-77.90393|0
La Berta|Camagüey|21.39068|-77.39884|0
La Bibijagua|Camagüey|21.32486|-77.99483|0
La Boca|Camagüey|21.60465|-77.09778|0
La Bodega|Camagüey|21.90927|-77.55277|0
La Cabera|Camagüey|21.23884|-78.29245|0
La Calzada|Camagüey|20.70028|-77.99472|0
La Candelaria|Camagüey|21.56752|-78.10042|0
La Candelaria|Camagüey|21.46406|-77.82103|0
La Cantera|Camagüey|21.5956|-77.82113|0
La Cantera de Guáimaro|Camagüey|21.12352|-77.3452|0
La Caoba|Camagüey|20.87431|-78.1224|0
La Caoba|Camagüey|20.87426|-78.12252|0
La Caobita|Camagüey|20.79755|-77.93941|0
La Carbonera|Camagüey|21.33222|-78.42472|0
La Carbonera|Camagüey|21.04697|-77.3613|0
La Caridad|Camagüey|21.38333|-77.93333|0
La Caridad|Camagüey|21.31667|-77.41667|0
La Caridad|Camagüey|21.08333|-77.43333|0
La Caridad|Camagüey|21.06667|-77.3|0
La Caridad|Camagüey|21.7|-77.66667|0
La Caridad|Camagüey|21.45|-77.63333|0
La Caridad|Camagüey|21.72984|-78.15581|0
La Caridad|Camagüey|21.66382|-78.39041|0
La Caridad|Camagüey|21.43565|-78.42173|0
La Caridad|Camagüey|21.1825|-78.02417|0
La Caridad|Camagüey|21.27151|-78.22588|0
La Caridad|Camagüey|21.41878|-77.30921|0
La Caridad Nueva|Camagüey|21.41076|-77.29225|0
La Caridad de las Cocinas|Camagüey|21.73333|-77.85|0
La Caridad de los Ángeles|Camagüey|21.15|-78.23333|0
La Carmita|Camagüey|20.78252|-77.87507|0
La Catalina|Camagüey|20.77615|-78.07501|0
La Cayera|Camagüey|21.29561|-77.29234|0
La Cañada|Camagüey|21.49864|-78.43756|0
La Ceiba|Camagüey|21.17954|-77.30395|0
La Ceiba|Camagüey|21.54187|-77.90411|0
La Ceiba|Camagüey|20.86569|-77.92938|0
La Ceibita|Camagüey|21.40149|-78.0914|0
La Ciega|Camagüey|20.97872|-77.97314|0
La Ciega|Camagüey|20.97907|-77.97235|0
La Ciento Treinta y Dos|Camagüey|21.85021|-77.9907|0
La Clarita|Camagüey|21.3025|-78.15639|0
La Clarita|Camagüey|21.27304|-78.16456|0
La Concepción|Camagüey|21.05|-77.38333|0
La Concepción|Camagüey|21.35689|-77.51921|0
La Concepción|Camagüey|20.89667|-77.77044|0
La Concepción|Camagüey|21.23623|-77.54199|0
La Concha|Camagüey|21.5318|-77.0212|0
La Concordia|Camagüey|21.25|-77.76667|0
La Conformidad|Camagüey|21.8|-77.81667|0
La Coralia|Camagüey|21.51144|-77.67412|0
La Cruz de Antón|Camagüey|21.42187|-77.68492|0
La Cuarenta y Dos|Camagüey|21.53275|-77.28715|0
La Cuarenta y Seis|Camagüey|21.66245|-78.15668|0
La Cuchilla|Camagüey|21.25678|-77.65533|0
La Cupertina|Camagüey|20.87606|-77.93151|0
La Curva de Peña|Camagüey|21.37478|-77.16516|0
La Cámara|Camagüey|21.59023|-77.58969|0
La Deseada|Camagüey|21.19036|-77.38288|0
La Deseada de la Carbonera|Camagüey|21.17882|-77.37425|0
La Diana|Camagüey|21.3026|-78.1808|0
La Disputa|Camagüey|21.28583|-77.31861|0
La División|Camagüey|21.03193|-78.30787|0
La Dos Quince|Camagüey|21.73464|-78.25141|0
La Duquesa|Camagüey|20.91667|-77.88333|0
La Elsa|Camagüey|21.01667|-78.05|0
La Emilia|Camagüey|20.82076|-77.95768|0
La Engracia|Camagüey|20.75458|-77.91935|0
La Entrada|Camagüey|21.58554|-77.79054|0
La Ermita|Camagüey|21.62099|-77.8633|0
La Esperanza|Camagüey|21.63556|-78.25722|0
La Esperanza|Camagüey|21.08063|-77.43143|0
La Esperanza|Camagüey|20.92169|-77.72391|0
La Esperanza|Camagüey|21.42615|-78.14717|0
La Esperanza|Camagüey|21.49736|-77.96784|0
La Esperanza de Senado|Camagüey|21.55108|-77.63372|0
La Estela|Camagüey|21.35102|-77.96918|0
La Estrella|Camagüey|21.55|-78.33333|0
La Estrella|Camagüey|21.21667|-77.56667|0
La Estrella|Camagüey|20.86667|-77.88333|0
La Estrella|Camagüey|20.98737|-77.67926|0
La Eternidad|Camagüey|21.78333|-77.83333|0
La Eugenia|Camagüey|21.43987|-77.52155|0
La Evangelina|Camagüey|21.1775|-77.30639|0
La Faja|Camagüey|21.60205|-77.59636|0
La Faja|Camagüey|20.7832|-77.9184|0
La Fe|Camagüey|21.61917|-78.27889|0
La Fe|Camagüey|21.44348|-77.53613|0
La Felicidad|Camagüey|21.84227|-78.03436|0
La Finca|Camagüey|21.69627|-78.12802|0
La Florida|Camagüey|21.08728|-77.7563|0
La Francia|Camagüey|20.98391|-77.84416|0
La Fundición|Camagüey|21.42851|-77.92186|0
La Gabriela|Camagüey|21.64624|-77.57991|0
La Gambusina|Camagüey|21.45|-78.26667|0
La Georgina|Camagüey|20.79485|-77.8867|0
La Georgina|Camagüey|21.33857|-77.92185|0
La Georgina|Camagüey|21.12827|-78.26403|0
La Gloria|Camagüey|20.86667|-77.9|0
La Gloria|Camagüey|20.71667|-78.0|0
La Gloria|Camagüey|21.72929|-77.64454|0
La Gloria|Camagüey|20.94229|-77.89988|0
La Guinea|Camagüey|21.36822|-77.13115|0
La Guérnica|Camagüey|21.00389|-77.77988|0
La Güirita|Camagüey|21.11667|-77.41667|0
La Habana|Camagüey|21.36139|-78.33611|0
La Hatuey Madrazo|Camagüey|21.08333|-77.58333|0
La Honda|Camagüey|20.77865|-77.87643|0
La Hormiga|Camagüey|21.19418|-78.13154|0
La Horqueta|Camagüey|21.19028|-77.85806|0
La Hortensia|Camagüey|21.53654|-78.33043|0
La Industria|Camagüey|21.14738|-77.4647|0
La Isabela|Camagüey|21.61741|-78.24761|0
La Jagua|Camagüey|21.79477|-77.82417|0
La Jagua|Camagüey|20.91038|-77.91789|0
La Jagua Arrocera|Camagüey|21.52874|-78.47039|0
La Jibarera|Camagüey|21.13389|-78.31701|0
La Juanita|Camagüey|21.79429|-77.87938|0
La Juanita|Camagüey|21.59378|-77.81722|0
La Juanita|Camagüey|21.52958|-77.2996|0
La Julita|Camagüey|21.69973|-78.30389|0
La Junta|Camagüey|21.79637|-77.95382|0
La Laguna|Camagüey|21.33333|-77.68333|0
La Larga|Camagüey|21.37877|-78.12393|0
La Larga|Camagüey|21.09206|-77.71781|0
La Lima|Camagüey|21.16456|-78.34876|0
La Lima|Camagüey|21.84319|-78.07761|0
La Lima|Camagüey|21.62359|-77.58647|0
La Loma|Camagüey|21.8|-78.15|0
La Loma|Camagüey|21.56667|-77.73333|0
La Loma|Camagüey|21.36667|-77.6|0
La Loma|Camagüey|21.23333|-77.88333|0
La Loma|Camagüey|21.12784|-77.48297|0
La Loma|Camagüey|21.12995|-77.89476|0
La Loma Jagüey|Camagüey|21.6|-77.58333|0
La Lucha|Camagüey|21.18333|-77.38333|0
La Lucha|Camagüey|21.46379|-77.72063|0
La Luisa|Camagüey|21.63472|-78.30389|0
La Macedonia|Camagüey|21.35944|-78.20028|0
La Madrid|Camagüey|21.91667|-78.06667|0
La Majasera|Camagüey|21.23055|-77.7803|0
La Margarita|Camagüey|21.08333|-77.35|0
La Marianita|Camagüey|20.77928|-77.89654|0
La Marina|Camagüey|21.27973|-77.46888|0
La Martica|Camagüey|21.41096|-78.11135|0
La Matanza|Camagüey|21.41715|-77.90381|0
La Matilde|Camagüey|21.1985|-77.65287|0
La Mina|Camagüey|21.11667|-77.4|0
La Moncloa|Camagüey|21.36667|-77.91667|0
La Mota|Camagüey|21.16845|-77.24488|0
La Nenita|Camagüey|21.50583|-78.27611|0
La Norma|Camagüey|21.26076|-77.67438|0
La Ochenta y Dos|Camagüey|21.80169|-77.9537|0
La Oliva|Camagüey|21.45946|-78.49673|0
La Oliva|Camagüey|21.40956|-78.00806|0
La Oriental|Camagüey|21.39806|-77.36932|0
La Palma|Camagüey|20.85|-77.9|0
La Palma|Camagüey|21.44169|-78.32861|0
La Panchita|Camagüey|21.52674|-77.6152|0
La Paz|Camagüey|20.98276|-77.88125|0
La Paz|Camagüey|21.29515|-77.91484|0
La Paz de Imías|Camagüey|21.67853|-77.81033|0
La Pelea|Camagüey|21.29639|-77.27028|0
La Permuta|Camagüey|21.47806|-78.32139|0
La Pollera|Camagüey|21.6607|-78.21404|0
La Pollera|Camagüey|21.24229|-78.17539|0
La Porfuerza|Camagüey|21.42819|-78.34454|0
La Porka|Camagüey|20.88333|-77.86667|0
La Potencia|Camagüey|21.3049|-77.68246|0
La Pre EIDE|Camagüey|21.88799|-78.0943|0
La Presa|Camagüey|21.21995|-78.05822|0
La Primera|Camagüey|20.979|-77.91776|0
La Primitiva|Camagüey|21.35|-77.91667|0
La Proenza|Camagüey|21.35|-77.9|0
La Providencia|Camagüey|21.8|-78.08333|0
La Prudencia|Camagüey|21.45977|-77.43272|0
La Prudenciana|Camagüey|21.45925|-77.43253|0
La Puerta|Camagüey|21.48333|-77.16667|0
La Puerta del Jobo|Camagüey|21.3538|-77.13527|0
La Punta|Camagüey|21.138|-77.81996|0
La Punta|Camagüey|21.27532|-77.90644|0
La Pérez Pérez|Camagüey|21.47559|-78.17584|0
La Quemada|Camagüey|20.95395|-77.99278|0
La Quinta|Camagüey|20.76667|-77.98333|0
La Quinta|Camagüey|21.64081|-78.21895|0
La Redonda|Camagüey|21.36504|-78.10117|0
La Redonda|Camagüey|21.82947|-77.78798|0
La Reforma|Camagüey|20.81667|-77.93333|0
La Reforma|Camagüey|21.15662|-77.50115|0
La Reserva|Camagüey|21.70417|-78.28083|0
La Rivera|Camagüey|21.02679|-78.10932|0
La Rosa|Camagüey|20.77857|-77.95681|0
La Rosalia|Camagüey|21.40004|-77.23444|0
La Rosalía|Camagüey|20.79583|-77.97306|0
La Serranita|Camagüey|21.3|-78.2|0
La Sesenta y Cuatro|Camagüey|21.9104|-78.18888|0
La Señorita|Camagüey|21.80117|-78.18087|0
La Soledad|Camagüey|21.39217|-77.51833|0
La Soledad|Camagüey|21.44386|-77.5446|0
La Teja Uno|Camagüey|21.41367|-77.21204|0
La Tomatera|Camagüey|21.37998|-78.39884|0
La Treinta y Cinco|Camagüey|21.62381|-78.2402|0
La Trinidad|Camagüey|21.85|-78.06667|0
La Trinidad|Camagüey|21.68333|-78.35|0
La Trinidad|Camagüey|21.3075|-77.27833|0
La Trinidad|Camagüey|21.03333|-77.38333|0
La Trinidad|Camagüey|21.48723|-78.0114|0
La Trinidad|Camagüey|21.15874|-78.0442|0
La Trinidad|Camagüey|21.32971|-78.43082|0
La Tumba|Camagüey|21.69111|-78.27583|0
La Tumba|Camagüey|21.60604|-77.65824|0
La Tumba|Camagüey|21.83422|-77.9765|0
La Unión|Camagüey|21.44107|-78.03329|0
La Unión|Camagüey|21.09109|-77.59155|0
La Vallita|Camagüey|21.43202|-78.13067|0
La Vega|Camagüey|21.36667|-77.61667|0
La Vega|Camagüey|21.08333|-77.81667|0
La Vega|Camagüey|21.23678|-77.5393|0
La Vega|Camagüey|20.80053|-78.01324|0
La Veguera|Camagüey|21.16822|-77.21889|0
La Veguita|Camagüey|21.70522|-77.95736|0
La Veinte y Cinco|Camagüey|21.02864|-77.49238|0
La Victoria|Camagüey|21.19437|-78.02853|0
La Victoria|Camagüey|21.48233|-77.72641|0
La Vigía|Camagüey|20.8125|-78.0975|0
La Virginia|Camagüey|21.09634|-77.88816|0
La Vistosa|Camagüey|21.14742|-77.79021|0
La Yaba|Camagüey|21.34541|-77.91947|0
La Yagruma|Camagüey|21.95465|-78.1128|0
La Yaya|Camagüey|21.15397|-77.58171|0
La Yolanda|Camagüey|21.40359|-78.34048|0
La Yolanda|Camagüey|21.24474|-77.62247|0
La Zoila|Camagüey|21.17323|-77.84198|0
Labrada|Camagüey|21.21667|-77.43333|0
Labrada|Camagüey|21.11667|-77.36667|0
Laguna Chica|Camagüey|21.7|-77.65|0
Laguna de Guano|Camagüey|21.04255|-78.3059|0
Lambedero|Camagüey|21.26667|-77.68333|0
Las Alegrías|Camagüey|20.99767|-78.33611|0
Las Anguilas|Camagüey|21.63333|-77.46667|0
Las Bocas|Camagüey|21.4863|-77.85131|0
Las Brisas|Camagüey|21.40963|-77.77336|0
Las Cabreras|Camagüey|21.18685|-77.18479|0
Las Campanas|Camagüey|21.72508|-78.30692|0
Las Carolinas|Camagüey|20.94991|-77.92201|0
Las Casimbas|Camagüey|20.94183|-77.8242|0
Las Catalinas|Camagüey|21.25006|-77.8363|0
Las Catalinas|Camagüey|21.5663|-78.1278|0
Las Catorce|Camagüey|21.70821|-77.66379|0
Las Ciegas|Camagüey|21.37833|-78.31833|0
Las Ciegas|Camagüey|21.62653|-78.10378|0
Las Cinco Caballerías|Camagüey|21.68071|-77.65412|0
Las Clavellinas|Camagüey|21.41869|-77.77336|0
Las Cruces|Camagüey|21.33709|-77.83696|0
Las Cruces|Camagüey|21.02389|-78.31611|0
Las Cruces|Camagüey|21.33661|-77.83732|0
Las Cuabas|Camagüey|21.39768|-77.77912|0
Las Delicias|Camagüey|21.35485|-77.91189|0
Las Delicias|Camagüey|21.70572|-77.52876|0
Las Delicias|Camagüey|21.14189|-77.9302|0
Las Delicias|Camagüey|21.40208|-77.17133|0
Las Delicias del Palmarito|Camagüey|21.33333|-77.93333|0
Las Flores|Camagüey|21.46158|-77.30952|0
Las Gineas|Camagüey|21.22694|-78.30611|0
Las Guanitas|Camagüey|21.50431|-77.46345|0
Las Guásimas|Camagüey|21.41667|-77.66667|0
Las Guásimas|Camagüey|21.2|-78.16667|0
Las Guásimas|Camagüey|21.64813|-77.66848|0
Las Güiras|Camagüey|21.67743|-77.93652|0
Las Lagunas|Camagüey|20.94359|-77.5916|0
Las Lajas|Camagüey|21.25|-77.95|0
Las Manzanas|Camagüey|21.14083|-77.19611|0
Las Martinas|Camagüey|21.52973|-78.14774|0
Las Marías|Camagüey|21.55608|-78.42785|0
Las Mercedes|Camagüey|21.96667|-78.13333|0
Las Mercedes|Camagüey|21.40978|-77.54536|0
Las Mercedes|Camagüey|21.38333|-78.48333|0
Las Mercedes|Camagüey|21.35|-77.9|0
Las Mercedes|Camagüey|21.1|-77.55|0
Las Mercedes|Camagüey|21.28123|-77.82887|0
Las Mercedes|Camagüey|21.28139|-77.82947|0
Las Mercedes|Camagüey|21.14889|-77.96735|0
Las Mercedes Numero Dos|Camagüey|21.51548|-78.2737|0
Las Mercedes Uno|Camagüey|21.28602|-78.11533|0
Las Mercedes de Limones|Camagüey|21.30278|-77.30167|0
Las Mercedes de Senado|Camagüey|21.55482|-77.647|0
Las Minas|Camagüey|21.41828|-77.68677|0
Las Mojas Dos|Camagüey|21.22733|-78.26742|0
Las Nuevas|Camagüey|21.31694|-77.15444|0
Las Palmas|Camagüey|21.75|-77.65|0
Las Parras|Camagüey|21.51913|-78.09887|0
Las Piedras|Camagüey|21.43539|-77.49003|0
Las Piedras|Camagüey|20.97416|-77.8507|0
Las Piedras|Camagüey|21.65968|-78.3582|0
Las Piedras|Camagüey|21.18901|-78.21482|0
Las Piedras de Zayas|Camagüey|21.54007|-78.35058|0
Las Pozas|Camagüey|21.12206|-77.35809|0
Las Providencias|Camagüey|21.56667|-77.66667|0
Las Pulgas|Camagüey|21.0|-77.55|0
Las Quinientas|Camagüey|21.35584|-78.04578|0
Las Tusas|Camagüey|21.54265|-78.1639|0
Las Veguitas|Camagüey|21.70532|-77.95745|0
Las Virtudes|Camagüey|21.43333|-77.66667|0
Las Virtudes|Camagüey|20.99078|-77.92332|0
Las Vueltas|Camagüey|21.09943|-77.76034|0
Las Ánimas|Camagüey|21.39668|-77.57026|0
Laura|Camagüey|21.79425|-77.92453|0
Lauretania|Camagüey|21.12198|-77.77671|0
Lenin|Camagüey|21.40519|-77.87523|0
Leyva Uno|Camagüey|21.20555|-78.19466|0
Limones|Camagüey|21.20626|-77.96616|0
Limpio Grande|Camagüey|21.31667|-78.16667|0
Lola|Camagüey|21.70307|-78.30089|0
Loma Azul|Camagüey|21.41661|-77.67921|0
Loma Blanca|Camagüey|21.81587|-78.13121|0
Loma Pineda|Camagüey|21.61782|-78.31533|0
Lombillo|Camagüey|21.77149|-77.873|0
Loreto|Camagüey|20.74924|-77.85459|0
Los Arrieros|Camagüey|20.9584|-77.73168|0
Los Bazanes|Camagüey|21.55432|-78.25501|0
Los Caimitos|Camagüey|21.20596|-77.13778|0
Los Cangilones|Camagüey|21.58333|-77.7|0
Los Cangilones|Camagüey|21.56243|-77.69079|0
Los Casinos|Camagüey|21.44364|-77.3654|0
Los Charquitos|Camagüey|21.51806|-78.47472|0
Los Cocos|Camagüey|20.76667|-77.85|0
Los Cocos|Camagüey|21.23117|-78.33203|0
Los Coguitos|Camagüey|20.89683|-77.91554|0
Los Corazones|Camagüey|21.22642|-77.16012|0
Los Corrales|Camagüey|21.51188|-77.02727|0
Los Dolores|Camagüey|21.05|-78.05|0
Los Dolores|Camagüey|21.46166|-77.62456|0
Los Dolores|Camagüey|21.23349|-77.83208|0
Los Dolores|Camagüey|21.04661|-77.74784|0
Los Filtros|Camagüey|21.54283|-77.28349|0
Los Güines|Camagüey|21.40972|-78.48917|0
Los Güiros|Camagüey|21.27866|-78.18638|0
Los Hornos|Camagüey|21.81029|-77.52992|0
Los Ingleses|Camagüey|20.82266|-78.09752|0
Los Inglesitos|Camagüey|21.36922|-77.93355|0
Los Leones|Camagüey|21.26119|-77.68199|0
Los Mayedos|Camagüey|21.21209|-77.16776|0
Los Melones|Camagüey|21.50167|-78.25722|0
Los Naranjos|Camagüey|20.90099|-77.709|0
Los Orientales|Camagüey|21.47291|-77.68455|0
Los Pilones|Camagüey|21.76619|-77.77231|0
Los Pinos|Camagüey|21.33069|-77.98408|0
Los Pitos|Camagüey|21.73056|-77.83833|0
Los Quemaditos|Camagüey|21.7483|-78.02779|0
Los Robles de Pueblo Viejo|Camagüey|20.86667|-77.76667|0
Los Sitios|Camagüey|21.39855|-78.39378|0
Los Sitios|Camagüey|21.07052|-78.16405|0
Los Toros Dos|Camagüey|21.12166|-78.1578|0
Los Villalobos|Camagüey|21.35828|-77.16958|0
Los Ángeles|Camagüey|21.66667|-77.93333|0
Los Ángeles|Camagüey|21.55336|-77.62025|0
Los Ángeles|Camagüey|21.48601|-77.64259|0
Los Ángeles|Camagüey|21.18086|-78.24183|0
Los Ángeles|Camagüey|21.57528|-78.41139|0
Los Ángeles|Camagüey|21.37328|-77.25503|0
Lugareño|Camagüey|21.54762|-77.47074|0
Macagua|Camagüey|21.53944|-78.27722|0
Macagua|Camagüey|21.73519|-77.71443|0
Macagual|Camagüey|21.83333|-77.98333|0
Macareño|Camagüey|20.76706|-77.85134|0
Maceo|Camagüey|21.73333|-78.1|0
Macuto|Camagüey|20.86667|-77.8|0
Macuto|Camagüey|20.83333|-77.83333|0
Macuto Dos|Camagüey|20.85212|-77.85065|0
Macuto Uno|Camagüey|20.87019|-77.84756|0
Maduro|Camagüey|21.91099|-78.09115|0
Magarabomba|Camagüey|21.684|-78.20702|0
Maisí|Camagüey|21.703|-77.70651|0
Mala Fama|Camagüey|21.46667|-78.3518|0
Mamanantuabo|Camagüey|21.77642|-78.1785|0
Mameyal|Camagüey|21.97662|-78.15332|0
Manantiales|Camagüey|21.29807|-78.25551|0
Manicaragua|Camagüey|21.08143|-77.97867|0
Manolín|Camagüey|21.01361|-77.74173|0
Manopla|Camagüey|20.72583|-77.8575|0
Manuela|Camagüey|21.59273|-78.36968|0
Manuelillo|Camagüey|21.05|-78.05|0
Manzanillo|Camagüey|21.36894|-78.24897|0
Margarita|Camagüey|21.85|-78.11667|0
Martí|Camagüey|21.14573|-77.44742|0
Martínez|Camagüey|21.31355|-77.30169|0
Martínez de Pino Tres|Camagüey|20.78079|-77.84939|0
Marujís|Camagüey|21.52213|-77.33148|0
María Dos|Camagüey|21.34633|-78.31152|0
María Lola|Camagüey|21.76346|-78.27018|0
María Luisa|Camagüey|21.8|-78.2|0
María Luisa|Camagüey|21.55462|-78.3382|0
María Tres|Camagüey|21.34169|-78.32619|0
María del Carmen|Camagüey|21.48299|-77.89957|0
Marín|Camagüey|20.91667|-78.13333|0
Mascota|Camagüey|21.71172|-78.30741|0
Matos|Camagüey|21.8|-78.23333|0
Mayito|Camagüey|21.23333|-77.63333|0
Mayito|Camagüey|21.2|-77.61667|0
Medianía|Camagüey|21.11667|-77.98333|0
Mejer|Camagüey|21.88333|-78.16667|0
Melones|Camagüey|21.35|-77.43333|0
Meneses|Camagüey|20.84524|-78.10774|0
Mercedes|Camagüey|21.51667|-78.21667|0
Mercedes|Camagüey|21.55|-77.6|0
Mercedes de Pulido|Camagüey|21.30389|-77.85972|0
Mestas|Camagüey|21.48333|-77.5|0
Miel|Camagüey|21.01309|-77.55158|0
Minas|Camagüey|21.48764|-77.6094|20863
Minas de Limones|Camagüey|21.47176|-77.83147|0
Miraflores|Camagüey|21.2022|-77.62686|0
Miranda|Camagüey|21.44248|-78.43737|0
Misión|Camagüey|21.71482|-78.27153|0
Modesta|Camagüey|21.36861|-78.13083|0
Mojacasabe|Camagüey|20.94009|-77.70936|0
Mola|Camagüey|21.42275|-77.9786|0
Mola|Camagüey|21.65528|-77.51577|0
Monte Grande|Camagüey|20.99915|-77.92708|0
Monte Grande|Camagüey|21.26354|-77.16681|0
Monte Grande ESBEC|Camagüey|21.01391|-77.9017|0
Monte Grande Plan Vianda|Camagüey|21.01746|-77.88067|0
Monte Oscuro|Camagüey|21.13333|-77.18333|0
Monte Oscuro|Camagüey|21.45582|-77.47763|0
Monte Oscuro|Camagüey|21.45602|-77.47759|0
Monte Quemado|Camagüey|21.38177|-77.33879|0
Montejo|Camagüey|21.35|-77.81667|0
Muñiz|Camagüey|21.58929|-78.21528|0
Máximo Gómez|Camagüey|21.63142|-77.55748|0
México|Camagüey|21.77508|-77.81404|0
México|Camagüey|21.29956|-77.55223|0
Najasa|Camagüey|21.07247|-77.7442|0
Nandin|Camagüey|21.82625|-78.11013|0
Narcisa|Camagüey|20.84301|-77.85469|0
Narciso|Camagüey|21.06667|-78.1|0
Nassau|Camagüey|21.65|-78.11667|0
Natalia|Camagüey|21.59179|-78.35397|0
Navarro|Camagüey|21.74015|-77.78943|0
Nazareno|Camagüey|21.6427|-78.37639|0
Nicaragua|Camagüey|21.17378|-77.85435|0
Nicaragua Libre|Camagüey|21.56622|-77.60951|0
Nueva Conquista|Camagüey|21.37984|-78.22998|0
Nueva Cupertina|Camagüey|20.8744|-77.92225|0
Nuevitas|Camagüey|21.54446|-77.26489|54022
Nuevo Palo Seco|Camagüey|21.1453|-77.32227|0
Nuevo Toro Dos|Camagüey|21.12006|-78.16572|0
Núñez|Camagüey|21.87916|-78.1684|0
Ocay|Camagüey|21.81466|-77.97244|0
Ocujal|Camagüey|20.98714|-77.86862|0
Ojo de Agua|Camagüey|21.60846|-78.35258|0
Ojo de Agua|Camagüey|21.95003|-78.18762|0
Olleta|Camagüey|21.055|-77.25806|0
Ordoqui|Camagüey|21.85|-77.98333|0
Oriente Rebelde|Camagüey|21.31305|-77.46912|0
Ortigal|Camagüey|21.56156|-78.23116|0
Otero Ali|Camagüey|21.45798|-78.16129|0
Pajones Dos|Camagüey|21.15436|-78.16708|0
Pajones Uno|Camagüey|21.1685|-78.17271|0
Palizón|Camagüey|20.96679|-78.27559|0
Palma City|Camagüey|21.78721|-77.765|0
Palma Soriano|Camagüey|21.02972|-78.01583|0
Palmarito|Camagüey|21.31667|-77.75|0
Palmarito|Camagüey|21.08333|-78.13333|0
Palmarito|Camagüey|21.23888|-77.44291|0
Palmarito Cuatro|Camagüey|21.32424|-78.21079|0
Palmarito Tres|Camagüey|21.31852|-78.21937|0
Palmarito Tres|Camagüey|21.31834|-78.21953|0
Palmarito Uno|Camagüey|21.30044|-78.25204|0
Palmarito Uno|Camagüey|21.30112|-78.24084|0
Palmarito de Sosa|Camagüey|21.07849|-78.12641|0
Palmas de Lucía|Camagüey|21.49752|-77.04146|0
Palmira|Camagüey|21.16715|-77.95637|0
Palo Seco|Camagüey|21.12164|-77.31288|0
Palomino|Camagüey|21.45972|-78.06167|0
Palomino|Camagüey|21.45|-78.1|0
Paradero de Lugareño|Camagüey|21.51366|-77.47203|0
Paraíso|Camagüey|21.23389|-77.78056|0
Paso Abierto|Camagüey|21.97278|-78.03722|0
Paso Lucas|Camagüey|21.16166|-78.28477|0
Paso de Lesca|Camagüey|21.60812|-77.84156|0
Pastoreo Dos|Camagüey|21.45978|-77.301|0
Patenque|Camagüey|21.53606|-77.6492|0
Patricio Lumumba|Camagüey|21.34815|-77.60349|0
Pedro López|Camagüey|20.8|-78.03333|0
Pelayo|Camagüey|20.83257|-77.87809|0
Peláez|Camagüey|21.71194|-78.17596|0
Peláez|Camagüey|21.23396|-77.2168|0
Penzacola|Camagüey|20.98203|-78.11637|0
Penzacola|Camagüey|20.98219|-78.11456|0
Perú|Camagüey|20.85|-77.86667|0
Piedrecitas|Camagüey|21.60948|-78.32322|0
Piloto|Camagüey|21.78333|-77.68333|0
Pina|Camagüey|21.72583|-77.90944|0
Pino|Camagüey|20.85174|-78.03754|0
Pino Cuatro|Camagüey|20.78943|-77.82721|0
Pino Tres|Camagüey|20.79513|-77.84026|0
Pino Uno|Camagüey|20.77411|-77.85497|0
Plan Vianda Jimaguayú|Camagüey|21.22038|-78.09996|0
Platanal|Camagüey|21.57055|-77.46942|0
Playa Bagá|Camagüey|21.47213|-77.26281|0
Playa Florida|Camagüey|21.40404|-78.56635|0
Playa Guaney|Camagüey|22.02981|-78.0278|0
Playa Jigüey|Camagüey|21.91113|-77.92711|0
Playa Los Pinos|Camagüey|21.70385|-77.24767|0
Playa Santa Lucía|Camagüey|21.55012|-77.03758|0
Pontezuela|Camagüey|21.58333|-78.01667|0
Por Fin|Camagüey|20.88333|-77.66667|0
Portugalete|Camagüey|21.41667|-77.90417|0
Porvenir|Camagüey|21.64194|-78.43583|0
Porvenir|Camagüey|21.35279|-78.28652|0
Potoncones|Camagüey|20.83333|-78.03333|0
Pozo de Vilató|Camagüey|21.66319|-77.80997|0
Primitiva|Camagüey|21.36667|-77.91667|0
Providencia|Camagüey|21.11496|-77.94652|0
Pueblo Mocho|Camagüey|21.26222|-77.79117|0
Pueblo Nuevo|Camagüey|21.79778|-78.08309|0
Pueblo Nuevo|Camagüey|21.5292|-78.2626|0
Pueblo Nuevo|Camagüey|21.6368|-78.1872|0
Pueblo Viejo|Camagüey|20.87252|-77.76929|0
Puerto Bufadero|Camagüey|21.55972|-77.23556|0
Puerto Escondido|Camagüey|20.93038|-77.57988|0
Puerto Piloto|Camagüey|21.78274|-77.68003|0
Puerto Tarafa|Camagüey|21.5618|-77.24408|0
Puerto de Pastelillo|Camagüey|21.54005|-77.22218|0
Punta Brava|Camagüey|21.25559|-77.90532|0
Punta Mangle|Camagüey|22.00731|-77.62206|0
Punta Piton|Camagüey|21.43|-77.7925|0
Punta San Juan|Camagüey|20.85501|-77.94546|0
Punta de Ganado|Camagüey|21.5179|-76.99481|0
Purísima|Camagüey|21.56667|-77.56667|0
Pérez|Camagüey|20.86667|-77.86667|0
Quang Trí|Camagüey|21.21967|-77.74848|0
Quemado Sao la Vaca|Camagüey|20.9|-77.83333|0
Quibúu|Camagüey|21.6|-78.16667|0
Rabelo|Camagüey|21.65615|-78.34947|0
Ramblazo de las Ovas|Camagüey|20.78333|-78.03333|0
Ramblazo el Lucero|Camagüey|20.86667|-78.11667|0
Ramona|Camagüey|21.58989|-78.3632|0
Ramón López Peña|Camagüey|21.22331|-78.28603|0
Ramón San Pelayo|Camagüey|20.83333|-77.98333|0
Raúl Peña|Camagüey|21.18812|-78.09697|0
Raúl Tres|Camagüey|20.89667|-78.15583|0
Raúl Uno|Camagüey|20.88291|-78.13571|0
Redención|Camagüey|21.43285|-77.52701|0
Regreso|Camagüey|21.56667|-77.46667|0
Reparto Imán|Camagüey|21.4|-77.95|0
Rescate de Sanguily|Camagüey|21.28481|-77.90887|0
Residencial|Camagüey|21.55084|-77.03838|0
Revolico|Camagüey|21.14026|-77.69439|0
Rincón Hondo|Camagüey|21.62035|-78.40236|0
Riverside|Camagüey|21.41014|-77.52402|0
Robertson|Camagüey|21.18333|-77.55|0
Rodofo Ramírez Equivel|Camagüey|21.37972|-78.39722|0
Rodolfo L. Yeras|Camagüey|21.2|-78.11667|0
Rodolfo R. Esquivel|Camagüey|21.51667|-78.36667|0
Rodríguez|Camagüey|20.76667|-77.88333|0
Río Abajo|Camagüey|21.66667|-78.11667|0
Río Lázaro|Camagüey|21.80167|-78.30583|0
Río Seco|Camagüey|21.35|-77.71667|0
Sabana Nueva|Camagüey|21.56667|-78.05|0
Sabana de Imías|Camagüey|21.69823|-77.75051|0
Sabana del Rincón de Porcayo|Camagüey|21.4|-78.13333|0
Sabanazo|Camagüey|21.95|-78.21667|0
Sabanilla|Camagüey|21.63333|-78.13333|0
Sabanilla|Camagüey|21.505|-78.33|0
Sabanilla|Camagüey|20.93338|-77.85251|0
Sabanilla|Camagüey|20.83231|-77.9567|0
Sabanilla|Camagüey|20.833|-77.95644|0
Sabanilla|Camagüey|21.41995|-77.9449|0
Saimí|Camagüey|21.71607|-77.72718|0
Salvador|Camagüey|21.65|-78.33333|0
Salvial|Camagüey|21.18676|-77.13343|0
San Agustín|Camagüey|21.73238|-78.21068|0
San Agustín|Camagüey|21.66361|-77.81056|0
San Agustín|Camagüey|21.18333|-77.71667|0
San Agustín|Camagüey|21.13333|-77.61667|0
San Agustín|Camagüey|21.11667|-77.55|0
San Agustín|Camagüey|20.75135|-78.00242|0
San Agustín|Camagüey|21.52713|-77.33664|0
San Alfredo|Camagüey|21.10472|-77.32019|0
San Andrés|Camagüey|21.93333|-78.2|0
San Antonio|Camagüey|21.745|-77.87861|0
San Antonio|Camagüey|21.7|-78.11667|0
San Antonio|Camagüey|21.22194|-77.25389|0
San Antonio|Camagüey|20.96917|-77.73694|0
San Antonio|Camagüey|21.49941|-77.63794|0
San Antonio|Camagüey|21.47241|-78.43936|0
San Antonio|Camagüey|21.03746|-77.63386|0
San Antonio|Camagüey|20.86519|-77.9472|0
San Antonio|Camagüey|21.39854|-78.02326|0
San Antonio Dumenigo|Camagüey|21.68944|-77.83361|0
San Bartolo|Camagüey|21.34427|-77.38275|0
San Basilio|Camagüey|21.41485|-77.17293|0
San Bernardo|Camagüey|21.33306|-77.56898|0
San Blas|Camagüey|21.33333|-77.85|0
San Blas|Camagüey|21.2|-77.73333|0
San Blas Este|Camagüey|21.33602|-77.864|0
San Blas Oeste|Camagüey|21.42011|-78.11785|0
San Bonifacio|Camagüey|20.98129|-78.03491|0
San Carlitos|Camagüey|21.21272|-77.86107|0
San Carlos|Camagüey|21.65442|-78.26248|0
San Carlos|Camagüey|21.31292|-77.84061|0
San Carlos Dos|Camagüey|21.04944|-78.10667|0
San Carlos Seis|Camagüey|21.03364|-78.11806|0
San Carlos Siete|Camagüey|21.07985|-78.04559|0
San Carlos Tres|Camagüey|21.04333|-78.09528|0
San Carlos Uno|Camagüey|21.07663|-78.10724|0
San Cayetano|Camagüey|21.16558|-77.96543|0
San Clemente|Camagüey|21.46667|-78.3|0
San Daniel|Camagüey|20.80173|-78.03249|0
San Diego|Camagüey|21.53333|-78.28333|0
San Diego|Camagüey|21.12503|-78.06098|0
San Diego Nuevo|Camagüey|21.49195|-78.10916|0
San Emilio|Camagüey|21.51667|-78.23333|0
San Esteban|Camagüey|21.2675|-77.27111|0
San Faustino|Camagüey|21.47442|-78.18659|0
San Federico|Camagüey|20.94083|-77.72611|0
San Felipe|Camagüey|20.86667|-77.76667|0
San Felipe|Camagüey|21.32558|-78.19831|0
San Fernando|Camagüey|21.07008|-77.67146|0
San Fernando|Camagüey|21.65|-78.31667|0
San Fernando|Camagüey|21.63333|-78.31667|0
San Fernando|Camagüey|20.98053|-77.83755|0
San Fernando|Camagüey|21.41667|-77.16667|0
San Fernando|Camagüey|21.46285|-77.96236|0
San Fernando|Camagüey|21.05093|-77.65181|0
San Francisco|Camagüey|21.38333|-77.93333|0
San Francisco|Camagüey|21.32444|-77.26389|0
San Francisco|Camagüey|21.13333|-78.0|0
San Francisco|Camagüey|21.13333|-77.13333|0
San Francisco|Camagüey|20.78333|-78.0|0
San Francisco|Camagüey|21.40355|-78.15167|0
San Francisco|Camagüey|21.22027|-77.18671|0
San Francisco|Camagüey|21.78185|-77.95723|0
San Francisco de Jucaral|Camagüey|21.26812|-77.25429|0
San Gerónimo|Camagüey|21.47191|-78.31223|0
San Ignacio|Camagüey|21.56865|-77.57497|0
San Isidro|Camagüey|21.33445|-77.84798|0
San Jacinto|Camagüey|20.81667|-78.1|0
San Jacinto|Camagüey|21.56114|-77.29015|0
San Jerónimo|Camagüey|21.11667|-77.35|0
San Joaquín|Camagüey|21.03333|-77.75|0
San Joaquín|Camagüey|21.55396|-78.55683|0
San Joaquín|Camagüey|21.68137|-78.38103|0
San José|Camagüey|21.06667|-77.36667|0
San José|Camagüey|21.61667|-77.77889|0
San José|Camagüey|21.5515|-78.43708|0
San José|Camagüey|20.89441|-77.87664|0
San José Uno|Camagüey|21.48711|-77.50365|0
San José de Palo Quemado|Camagüey|21.13333|-77.45|0
San José de Palomares|Camagüey|21.02646|-77.80559|0
San José de Palomino|Camagüey|21.22222|-77.84806|0
San José de la Aurora|Camagüey|21.01667|-77.66667|0
San José de la Laguna|Camagüey|21.57084|-78.00154|0
San José de los Cocos|Camagüey|21.31476|-77.73412|0
San José de los Jíbaros|Camagüey|21.29366|-78.03052|0
San José del Cayo|Camagüey|21.21259|-77.27524|0
San José del Paraíso|Camagüey|21.21348|-77.79216|0
San Juan|Camagüey|21.18333|-77.4|0
San Juan|Camagüey|21.18333|-77.36667|0
San Juan Bosco|Camagüey|21.49414|-78.31742|0
San Juan de Dios|Camagüey|20.83333|-78.1|0
San Juan de Dios|Camagüey|21.77256|-78.09877|0
San Juan de las Cruces|Camagüey|21.58229|-77.68128|0
San Lorenzo|Camagüey|21.51667|-78.21667|0
San Luis|Camagüey|21.6|-78.2|0
San Luis|Camagüey|20.9|-77.78333|0
San Luis|Camagüey|21.04326|-77.84806|0
San Luis de las Deseadas|Camagüey|21.18333|-77.36667|0
San Manuel|Camagüey|21.31667|-77.43333|0
San Manuel|Camagüey|21.0|-77.65|0
San Manuel|Camagüey|20.91381|-77.80496|0
San Miguel|Camagüey|20.83065|-78.07115|0
San Miguel|Camagüey|21.12294|-77.82495|0
San Miguel de Bagá|Camagüey|21.42714|-77.3268|0
San Miguelito|Camagüey|21.37983|-77.94651|0
San Nicolás|Camagüey|21.55|-77.63333|0
San Nicolás|Camagüey|21.47167|-78.42056|0
San Pablo|Camagüey|21.64954|-78.26886|0
San Pablo|Camagüey|21.34769|-78.04744|0
San Pablo|Camagüey|21.24536|-77.31642|0
San Pedro|Camagüey|20.76612|-77.88244|0
San Pedro|Camagüey|21.25474|-77.53243|0
San Pedro de Cacocum|Camagüey|21.45806|-77.81417|0
San Rafael|Camagüey|21.5491|-77.60746|0
San Rafael|Camagüey|21.35|-77.9|0
San Rafael|Camagüey|21.2|-77.45|0
San Rafael|Camagüey|21.78058|-78.10627|0
San Rafael|Camagüey|21.17725|-77.90575|0
San Rafael|Camagüey|20.79603|-77.97273|0
San Rafael|Camagüey|21.79428|-77.77112|0
San Rafael|Camagüey|21.29324|-77.3892|0
San Ramón|Camagüey|21.61667|-78.21667|0
San Ramón|Camagüey|21.45|-77.93333|0
San Ramón|Camagüey|21.4|-77.55|0
San Ramón|Camagüey|21.02889|-78.12|0
San Ramón de Macagua|Camagüey|21.71778|-77.89167|0
San Ramón de Palizón|Camagüey|21.06667|-78.16667|0
San Ramón del Yabunal|Camagüey|21.06667|-78.2|0
San Salvador|Camagüey|21.43773|-78.28024|0
San Serapio|Camagüey|21.44352|-77.70384|0
San Severo|Camagüey|21.71667|-77.91667|0
San Vicente|Camagüey|21.17989|-77.94716|0
Santa Adela|Camagüey|20.97633|-77.88679|0
Santa Adela|Camagüey|20.9101|-77.70251|0
Santa Ana|Camagüey|21.54361|-77.58976|0
Santa Ana|Camagüey|21.43951|-77.97941|0
Santa Catalina|Camagüey|20.95|-77.65|0
Santa Cecilia|Camagüey|20.76667|-77.98333|0
Santa Clara|Camagüey|20.73333|-77.98333|0
Santa Cruz|Camagüey|21.78333|-77.66667|0
Santa Cruz|Camagüey|21.54475|-77.67098|0
Santa Cruz del Sur|Camagüey|20.71549|-77.99551|34601
Santa Elena|Camagüey|21.654|-77.52092|0
Santa Elena|Camagüey|21.5274|-77.44201|0
Santa Elena|Camagüey|21.02781|-78.32409|0
Santa Elia|Camagüey|21.18867|-77.98427|0
Santa Eva|Camagüey|21.41667|-77.36667|0
Santa Fe|Camagüey|21.26278|-77.88889|0
Santa Gertrudis|Camagüey|21.26335|-78.19625|0
Santa Gertrudis|Camagüey|21.45056|-78.39917|0
Santa Isabel|Camagüey|21.26667|-77.95|0
Santa Isabel|Camagüey|21.61667|-77.66667|0
Santa Isabel|Camagüey|21.29676|-77.92219|0
Santa Isabel|Camagüey|21.42091|-77.44068|0
Santa Justa|Camagüey|21.15|-78.2|0
Santa Lucía|Camagüey|21.08333|-78.15|0
Santa Lucía|Camagüey|21.38567|-77.16729|0
Santa Lucía Dos|Camagüey|21.0805|-78.13981|0
Santa Mariá|Camagüey|21.1|-77.56667|0
Santa Marta|Camagüey|21.13417|-77.29917|0
Santa Martha|Camagüey|21.11424|-77.57178|0
Santa María|Camagüey|21.16667|-77.53333|0
Santa María|Camagüey|21.49111|-77.33398|0
Santa Paula|Camagüey|21.00633|-78.01115|0
Santa Rita|Camagüey|21.56667|-77.61667|0
Santa Rita|Camagüey|20.78444|-78.00944|0
Santa Rita|Camagüey|21.36017|-77.66535|0
Santa Rita|Camagüey|21.10111|-77.14778|0
Santa Rita|Camagüey|21.40006|-78.41324|0
Santa Rita|Camagüey|21.52537|-77.26897|0
Santa Rita|Camagüey|21.44658|-77.96474|0
Santa Rosa|Camagüey|21.63274|-78.0559|0
Santa Rosa|Camagüey|21.31667|-77.7|0
Santa Rosa|Camagüey|21.56617|-77.62861|0
Santa Rosa|Camagüey|21.2767|-78.069|0
Santa Rosa|Camagüey|21.21706|-77.91088|0
Santa Rosa de Bainoa|Camagüey|21.68333|-77.96667|0
Santa Rosalía|Camagüey|21.56667|-77.73333|0
Santa Rufina|Camagüey|21.39222|-77.97333|0
Santa Rufina|Camagüey|20.9906|-77.76118|0
Santa Rufina|Camagüey|20.9|-77.83333|0
Santa Susana|Camagüey|21.66667|-77.8|0
Santa Teresa|Camagüey|21.36667|-77.63333|0
Santa Teresa|Camagüey|21.81667|-78.15|0
Santa Teresa|Camagüey|21.38751|-77.9921|0
Santa Teresa|Camagüey|21.38742|-77.99261|0
Santa Teresa|Camagüey|20.98588|-77.99058|0
Santa Teresa Dos|Camagüey|21.488|-77.84726|0
Santa Úrsula|Camagüey|21.18333|-77.4|0
Santo Domingo|Camagüey|21.41667|-77.48333|0
Santo Domingo|Camagüey|21.27793|-77.79979|0
Santo Domingo|Camagüey|21.01982|-78.37594|0
Santo Domingo Uno|Camagüey|21.002|-77.50218|0
Santo Tomás|Camagüey|21.63917|-77.82056|0
Santo Tomás|Camagüey|21.63878|-77.81907|0
Sao Tumbado|Camagüey|21.38583|-78.06917|0
Sao de Palma|Camagüey|21.78333|-78.15|0
Sedane|Camagüey|21.76667|-78.1|0
Senado|Camagüey|21.54807|-77.59638|0
Seoane|Camagüey|21.77892|-78.14207|0
Sibanicú|Camagüey|21.23631|-77.52561|16856
Siboney|Camagüey|21.2439|-77.67279|0
Sierra Maestra|Camagüey|20.94615|-78.21854|0
Siete Palmas|Camagüey|20.98741|-78.19197|0
Siete de Diciembre|Camagüey|20.99866|-77.50198|0
Simón Bolívar|Camagüey|21.25902|-77.66029|0
Sitio Alegre|Camagüey|21.26537|-77.69042|0
Sitio Viejo|Camagüey|21.28736|-77.44683|0
Sitio del Medio|Camagüey|20.86455|-77.99077|0
Socorro|Camagüey|21.68306|-78.27444|0
Sofía|Camagüey|21.25|-77.7|0
Sola|Camagüey|21.67397|-77.68237|0
Sonora|Camagüey|21.56667|-77.53333|0
Sorpresa|Camagüey|21.61667|-77.48333|0
Sosa Dos|Camagüey|21.36556|-77.08278|0
Sosa Uno|Camagüey|21.37083|-77.07833|0
Susana|Camagüey|21.57325|-78.36308|0
Suspiro|Camagüey|21.56667|-77.5|0
Tabor|Camagüey|21.91667|-78.18333|0
Tabor|Camagüey|21.9041|-78.23378|0
Taburete|Camagüey|21.4|-77.98333|0
Tacones|Camagüey|20.89991|-77.69594|0
Tamarindo|Camagüey|21.4|-77.9|0
Tana|Camagüey|21.1|-77.48333|0
Tararacos|Camagüey|21.57453|-77.05334|0
Tarugo|Camagüey|21.33333|-78.2|0
Tayabito MINAZ|Camagüey|21.33603|-77.85901|0
Tejón|Camagüey|21.25935|-78.12567|0
Telemaco|Camagüey|21.35619|-77.81751|0
Telesforo|Camagüey|21.53333|-77.61667|0
Tibisial|Camagüey|21.66|-77.915|0
Tienda de Guaicanamar|Camagüey|20.98333|-77.91667|0
Tomás Rojas|Camagüey|21.57065|-78.41568|0
Toro Dos|Camagüey|21.12138|-78.15766|0
Toro Uno|Camagüey|21.13645|-78.1582|0
Toros Tres|Camagüey|21.11806|-78.15139|0
Trabuco|Camagüey|21.50118|-78.40679|0
Tranquera de Piedra|Camagüey|20.98863|-77.93735|0
Trinidad|Camagüey|20.86667|-77.85|0
Triunfo|Camagüey|21.93453|-78.20614|0
Triunfo de la Revolución|Camagüey|21.05985|-77.28995|0
Truffin|Camagüey|21.63073|-77.64799|0
Turcios Lima|Camagüey|21.50919|-77.37535|0
Ulises|Camagüey|21.2|-77.61667|0
Urabo|Camagüey|21.59208|-78.10115|0
Valle Grande|Camagüey|21.32565|-78.16622|0
Varela|Camagüey|21.37891|-77.66237|0
Varona|Camagüey|20.93333|-78.03333|0
Vaticano|Camagüey|21.28828|-78.27763|0
Vega Dos|Camagüey|21.14764|-78.23122|0
Veinte Aniversario|Camagüey|21.15747|-78.29098|0
Veintiuno de Septiembre|Camagüey|21.02411|-77.94021|0
Venera|Camagüey|21.32823|-78.07086|0
Veracruz|Camagüey|21.08726|-78.0286|0
Verraco Gordo|Camagüey|21.01499|-77.61073|0
Versalles|Camagüey|21.99281|-77.63557|0
Vertientes|Camagüey|21.25892|-78.14932|29704
Vialla|Camagüey|20.98389|-77.58167|0
Vianones|Camagüey|21.34972|-78.39889|0
Viaró|Camagüey|21.78333|-77.6|0
Victoria|Camagüey|21.84406|-78.09881|0
Victoria de Girón|Camagüey|21.64343|-77.66555|0
Victoria de Girón|Camagüey|21.3641|-77.16833|0
Victorino|Camagüey|21.1141|-77.99085|0
Vidot|Camagüey|21.28493|-77.81627|0
Vigil|Camagüey|21.36667|-77.41667|0
Vigía|Camagüey|20.81112|-78.06735|0
Vigía|Camagüey|20.81083|-78.06767|0
Vilató|Camagüey|21.66693|-77.8109|0
Villa Belkis|Camagüey|21.3|-77.93333|0
Villa Feliz|Camagüey|21.25423|-77.46451|0
Villalobos Uno|Camagüey|21.33675|-77.17364|0
Vista Alegre|Camagüey|20.98596|-78.03577|0
Vista Alegre|Camagüey|21.31667|-77.3|0
Vista Alegre|Camagüey|21.46154|-78.23125|0
Vista Alegre|Camagüey|21.42906|-78.10516|0
Vista Hermosa|Camagüey|20.88782|-77.9248|0
Vista Hermosa|Camagüey|21.27779|-77.79969|0
Vista Hermosa|Camagüey|21.17748|-78.00838|0
Vista Hermosa|Camagüey|21.0136|-77.99944|0
Vista Hermosa|Camagüey|21.52361|-78.29889|0
Vista Hermosa|Camagüey|21.16488|-77.96345|0
Vista del Príncipe|Camagüey|21.27969|-77.95036|0
Yabunal|Camagüey|21.66324|-77.78485|0
Yaguabo|Camagüey|20.7563|-77.90173|0
Yaguabo|Camagüey|20.75983|-77.90099|0
Yamagua|Camagüey|21.71389|-78.29972|0
Yanaguabo|Camagüey|21.16173|-77.91515|0
Yara|Camagüey|21.68|-77.68959|0
Yaraguanal|Camagüey|21.63333|-78.03333|0
Yumaisy|Camagüey|21.35493|-77.35989|0
Zorral|Camagüey|21.01667|-77.56667|0
Abras Grandes|Ciego de Ávila|22.16099|-79.02404|0
Adela|Ciego de Ávila|21.80083|-78.85028|0
Administración|Ciego de Ávila|22.25|-78.86667|0
Aguacate|Ciego de Ávila|22.03333|-78.66667|0
Aguas de Villa Clara|Ciego de Ávila|22.03518|-78.95329|0
Aguedita|Ciego de Ávila|22.01667|-78.73333|0
Ajosinao|Ciego de Ávila|22.16028|-78.90306|0
Albertina|Ciego de Ávila|21.78806|-78.855|0
Alecria|Ciego de Ávila|21.69223|-78.7388|0
Alonso|Ciego de Ávila|21.73333|-78.36667|0
Alonzo|Ciego de Ávila|21.71667|-78.35|0
Altagracia|Ciego de Ávila|21.70047|-78.54398|0
Altamira|Ciego de Ávila|21.94778|-78.97417|0
Amarillo|Ciego de Ávila|22.06667|-78.46667|0
Amin Klay|Ciego de Ávila|22.20437|-78.91665|0
Andreita Veinticinco|Ciego de Ávila|22.22042|-78.81676|0
Anguillero|Ciego de Ávila|22.1986|-78.81801|0
Angélica|Ciego de Ávila|21.90611|-78.92417|0
Antonio Telles|Ciego de Ávila|21.86722|-78.81806|0
Aníbal Madrigal|Ciego de Ávila|22.14157|-78.98979|0
Aquelarre|Ciego de Ávila|21.72646|-78.74047|0
Arango|Ciego de Ávila|21.77389|-78.925|0
Argelia Libre|Ciego de Ávila|21.84283|-78.43814|0
Armantina|Ciego de Ávila|22.12214|-78.88702|0
Arroyo Prieto Uno|Ciego de Ávila|22.28361|-78.94389|0
Baraguá|Ciego de Ávila|21.68216|-78.62567|15268
Barbita|Ciego de Ávila|22.18333|-78.96667|0
Barinca|Ciego de Ávila|22.01879|-78.93909|0
Barroso|Ciego de Ávila|21.67189|-78.87512|0
Baró|Ciego de Ávila|21.72111|-78.75667|0
Bernal Siete|Ciego de Ávila|21.83333|-79.08333|0
Bernaly|Ciego de Ávila|21.84722|-79.08111|0
Betancourt Tres|Ciego de Ávila|22.00846|-78.30343|0
Betancourt Uno|Ciego de Ávila|22.03239|-78.30308|0
Biajaca Gorda|Ciego de Ávila|22.09167|-78.92|0
Blanquizal|Ciego de Ávila|22.07472|-78.85583|0
Boca Potrero|Ciego de Ávila|21.89028|-78.36167|0
Boca de Potrero|Ciego de Ávila|21.93333|-78.35|0
Bocanasa|Ciego de Ávila|21.93502|-78.38662|0
Bolivia|Ciego de Ávila|22.08444|-78.34068|0
Boquerón|Ciego de Ávila|22.17167|-79.02139|0
Bravo|Ciego de Ávila|21.7079|-78.7301|0
Buen Amigo|Ciego de Ávila|21.95427|-78.72117|0
Buena Vista|Ciego de Ávila|21.94417|-78.75963|0
Buenavista|Ciego de Ávila|22.07416|-78.42421|0
Buey de Oro|Ciego de Ávila|21.9136|-78.66407|0
Caballo Dos|Ciego de Ávila|21.76944|-78.81444|0
Caballé|Ciego de Ávila|21.75007|-78.7804|0
Caballé|Ciego de Ávila|21.75286|-78.7825|0
Cabrera|Ciego de Ávila|22.21667|-78.85|0
Cacahual Nuevo|Ciego de Ávila|21.98752|-78.62238|0
Cacahual Viejo|Ciego de Ávila|21.9798|-78.63188|0
Caguazal|Ciego de Ávila|21.85982|-78.85565|0
Caimito|Ciego de Ávila|21.87734|-78.30443|0
Caimito|Ciego de Ávila|21.87644|-78.3056|0
Caimito Uno|Ciego de Ávila|21.86947|-78.31822|0
Camalote|Ciego de Ávila|21.8225|-78.81417|0
Cambio|Ciego de Ávila|21.91898|-78.63039|0
Campamento|Ciego de Ávila|21.97556|-78.80745|0
Campo Hatuey|Ciego de Ávila|21.92238|-78.9877|0
Candelaria|Ciego de Ávila|21.98884|-78.79562|0
Cangalito|Ciego de Ávila|21.9875|-78.80778|0
Caobal|Ciego de Ávila|22.11542|-79.02041|0
Capitanía|Ciego de Ávila|22.25617|-78.57854|0
Caracol|Ciego de Ávila|22.04673|-78.59314|0
Carlos Lens|Ciego de Ávila|22.11667|-78.58333|0
Carrillo|Ciego de Ávila|22.00859|-78.36643|0
Carrillo|Ciego de Ávila|21.65775|-78.59425|0
Cartagena|Ciego de Ávila|21.93444|-78.35639|0
Casa Blanca|Ciego de Ávila|22.11156|-78.91802|0
Casimba|Ciego de Ávila|21.92268|-78.70562|0
Casimba|Ciego de Ávila|21.6724|-78.59368|0
Casimbitas|Ciego de Ávila|21.95384|-78.60629|0
Castillo|Ciego de Ávila|21.66417|-78.92861|0
Casualidad|Ciego de Ávila|21.92301|-78.73265|0
Cayito|Ciego de Ávila|21.88708|-78.92502|0
Cayo Ceniza|Ciego de Ávila|22.11035|-78.68764|0
Cayo Coco|Ciego de Ávila|22.5112|-78.38886|0
Cayo Guillermo|Ciego de Ávila|22.59698|-78.6688|0
Cayo Largo|Ciego de Ávila|22.0578|-78.47353|0
Cebadero Los Corrales|Ciego de Ávila|22.31667|-78.88333|0
Ceballos|Ciego de Ávila|21.95035|-78.73956|0
Ceiba Grande|Ciego de Ávila|22.2|-78.73333|0
Ceja de Monte|Ciego de Ávila|22.0|-78.7|0
Ceja de los Cocos|Ciego de Ávila|21.92976|-78.26958|0
Cerro Pelado|Ciego de Ávila|21.91963|-78.83592|0
Chacha Quesada|Ciego de Ávila|21.81626|-78.55572|0
Chambas|Ciego de Ávila|22.19265|-78.91414|24114
Chapeiro|Ciego de Ávila|21.86667|-78.23333|0
Charco Hondo|Ciego de Ávila|22.04449|-78.87332|0
Chillante|Ciego de Ávila|22.05294|-78.62429|0
Ciego de Ávila|Ciego de Ávila|21.8422|-78.76034|142027
Cienfuegos|Ciego de Ávila|22.23383|-78.91987|0
Ciro Frías|Ciego de Ávila|22.2512|-78.58409|0
Ciro Redondo|Ciego de Ávila|22.01921|-78.70365|29560
Ciudad de la Juventud|Ciego de Ávila|21.75184|-78.93162|0
Cloroberto Echemendia|Ciego de Ávila|21.86222|-78.72231|0
Cobos|Ciego de Ávila|21.9|-78.68333|0
Collazo|Ciego de Ávila|21.72833|-78.76|0
Colmena|Ciego de Ávila|22.13333|-78.68333|0
Colmenar|Ciego de Ávila|22.11222|-78.67077|0
Colmenar|Ciego de Ávila|21.89972|-78.77528|0
Colorado|Ciego de Ávila|21.76862|-78.6156|0
Comandante Fajardo|Ciego de Ávila|22.25374|-78.56142|0
Concho Martínez|Ciego de Ávila|21.79239|-78.66637|0
Coralia|Ciego de Ávila|22.15238|-78.74344|0
Corcho|Ciego de Ávila|21.76778|-79.0525|0
Corea|Ciego de Ávila|21.85698|-78.37976|0
Corojal|Ciego de Ávila|21.88667|-79.05583|0
Corojito|Ciego de Ávila|22.18472|-78.86306|0
Corojo|Ciego de Ávila|21.69395|-78.4644|0
Corral|Ciego de Ávila|22.1|-78.4|0
Corral|Ciego de Ávila|21.71222|-78.76222|0
Corrales Cuatro|Ciego de Ávila|22.33495|-78.84022|0
Costanera|Ciego de Ávila|22.3|-78.91667|0
Coxaquena|Ciego de Ávila|21.93333|-78.68333|0
Crucero Camejo|Ciego de Ávila|22.17011|-78.82134|0
Crucero Pitajones|Ciego de Ávila|21.71193|-78.81572|0
Crucero Pitajones|Ciego de Ávila|21.71806|-78.81278|0
Crucero de Baraguá|Ciego de Ávila|21.78552|-78.60329|0
Crucero de Gaspar|Ciego de Ávila|21.74981|-78.53134|0
Crucero de Guayacanes|Ciego de Ávila|21.89476|-78.92721|0
Crucero de Limpiones|Ciego de Ávila|21.96566|-78.73877|0
Crucero de Linares|Ciego de Ávila|21.75507|-78.54197|0
Crucero de Quesada|Ciego de Ávila|21.80911|-78.65116|0
Crucero de Teresita|Ciego de Ávila|21.93535|-79.02322|0""",
        """Cuatro Caminos|Ciego de Ávila|22.04218|-78.75656|0
Cuatro Caminos|Ciego de Ávila|22.08306|-78.85056|0
Cuatro Caminos Nuevo|Ciego de Ávila|22.04019|-78.75172|0
Cuéllar|Ciego de Ávila|21.6613|-78.42735|0
Damují|Ciego de Ávila|22.01686|-78.65323|0
Delia|Ciego de Ávila|21.8|-78.7|0
Delia|Ciego de Ávila|21.96066|-78.52232|0
Delicias|Ciego de Ávila|21.89917|-78.76139|0
Derramadero|Ciego de Ávila|21.74446|-79.02768|0
Desengaño|Ciego de Ávila|22.01783|-78.62029|0
Desquite|Ciego de Ávila|21.69194|-78.95472|0
Diecisiete de Mayo|Ciego de Ávila|21.80824|-78.44464|0
Dieppa|Ciego de Ávila|22.09649|-78.33945|0
Dificultad|Ciego de Ávila|21.80333|-78.84861|0
Dolores|Ciego de Ávila|21.75181|-78.78009|0
Dolores Betancourt|Ciego de Ávila|21.66667|-78.6|0
Domínguez|Ciego de Ávila|21.70453|-78.81877|0
Dos Amigos|Ciego de Ávila|21.71|-78.79361|0
Dos Hermanas|Ciego de Ávila|21.68694|-78.86111|0
Dos Hermanas|Ciego de Ávila|22.08055|-78.62511|0
Dos Hermanas|Ciego de Ávila|22.26856|-78.83448|0
Dos Palmas|Ciego de Ávila|21.75686|-78.65907|0
Ecil|Ciego de Ávila|22.10317|-78.65925|0
Edén|Ciego de Ávila|22.02007|-78.58019|0
Efraín Hurtado|Ciego de Ávila|21.9628|-78.94379|0
El Aguacate|Ciego de Ávila|22.07331|-78.90887|0
El Aguacate|Ciego de Ávila|21.86802|-78.38429|0
El Ahorcado|Ciego de Ávila|21.77507|-79.07555|0
El Alba|Ciego de Ávila|21.71384|-78.71771|0
El Americano|Ciego de Ávila|21.7753|-79.03174|0
El Amparo|Ciego de Ávila|21.7349|-78.85094|0
El Anoncillo|Ciego de Ávila|22.34984|-78.83995|0
El Asiento|Ciego de Ávila|21.74674|-78.72642|0
El Asiento|Ciego de Ávila|22.24926|-78.88419|0
El Azufre|Ciego de Ávila|21.95064|-78.84114|0
El Azufre|Ciego de Ávila|21.94986|-78.8413|0
El Barrito|Ciego de Ávila|22.11626|-78.70137|0
El Barro|Ciego de Ávila|22.08255|-78.71881|0
El Baño|Ciego de Ávila|22.12208|-78.96455|0
El Cafetal|Ciego de Ávila|22.10477|-78.90733|0
El Calvario|Ciego de Ávila|22.15465|-78.83812|0
El Camalote|Ciego de Ávila|21.83333|-78.56667|0
El Canario|Ciego de Ávila|21.84105|-78.44113|0
El Capitán|Ciego de Ávila|21.83952|-78.6511|0
El Carmen|Ciego de Ávila|22.08333|-78.55|0
El Carmen|Ciego de Ávila|22.01167|-78.95|0
El Carmen|Ciego de Ávila|21.94583|-78.86926|0
El Carmen|Ciego de Ávila|21.7829|-78.8645|0
El Carmen|Ciego de Ávila|21.79515|-78.45749|0
El Carmen|Ciego de Ávila|21.79194|-78.82222|0
El Cartucho|Ciego de Ávila|21.92904|-78.66094|0
El Cayo Entero|Ciego de Ávila|21.69528|-79.045|0
El Cedro|Ciego de Ávila|21.87363|-78.64358|0
El Clavo|Ciego de Ávila|21.71364|-78.46045|0
El Cocal|Ciego de Ávila|22.08333|-78.55|0
El Coco|Ciego de Ávila|22.03693|-78.74599|0
El Colmenar|Ciego de Ávila|21.88685|-78.78681|0
El Colonel|Ciego de Ávila|21.78028|-78.25667|0
El Corojo|Ciego de Ávila|22.03833|-78.76528|0
El Delirio|Ciego de Ávila|21.88349|-78.80747|0
El Dátil|Ciego de Ávila|21.87639|-78.8925|0
El Falfan|Ciego de Ávila|21.94844|-78.95337|0
El Frutero|Ciego de Ávila|21.83099|-78.56945|0
El Guanito|Ciego de Ávila|21.80583|-78.52828|0
El Güiro|Ciego de Ávila|21.83026|-78.89449|0
El Hato|Ciego de Ávila|21.94417|-78.96556|0
El Hicaco|Ciego de Ávila|21.81667|-78.73333|0
El Holandés|Ciego de Ávila|22.24678|-78.57613|0
El Inglés|Ciego de Ávila|22.13245|-78.74134|0
El Jazmín|Ciego de Ávila|22.08333|-78.55|0
El Jobito|Ciego de Ávila|21.81972|-78.26306|0
El Jobo|Ciego de Ávila|21.78333|-78.2|0
El Junco|Ciego de Ávila|22.04559|-78.93131|0
El Laurel Hechemendía|Ciego de Ávila|21.75|-78.97889|0
El Mambisito|Ciego de Ávila|21.78814|-78.67964|0
El Mamey|Ciego de Ávila|21.92972|-78.83806|0
El Mameyal|Ciego de Ávila|21.90419|-78.91987|0
El Mango|Ciego de Ávila|21.82528|-79.05694|0
El Mango|Ciego de Ávila|21.96475|-78.53584|0
El Manguito|Ciego de Ávila|21.70716|-79.05658|0
El Maniadero|Ciego de Ávila|21.88611|-78.84583|0
El Marino|Ciego de Ávila|22.15339|-78.98235|0
El Mexicano|Ciego de Ávila|21.84233|-78.42883|0
El Migial|Ciego de Ávila|22.03952|-78.6557|0
El Milagro|Ciego de Ávila|21.87875|-78.98568|0
El Modelo|Ciego de Ávila|21.74583|-79.10139|0
El Naranjal|Ciego de Ávila|21.90694|-78.99194|0
El Obelisco|Ciego de Ávila|21.89469|-78.75925|0
El Ocuje|Ciego de Ávila|22.06811|-78.77677|0
El Palmar|Ciego de Ávila|22.03045|-78.86905|0
El Palmar|Ciego de Ávila|22.07556|-78.77833|0
El Palmar|Ciego de Ávila|21.85351|-78.7953|0
El Paraíso|Ciego de Ávila|22.11667|-78.61667|0
El Pasto|Ciego de Ávila|21.81306|-78.9425|0
El Pastoreo|Ciego de Ávila|21.792|-78.61588|0
El Pericón|Ciego de Ávila|22.17675|-78.94258|0
El Peñón|Ciego de Ávila|22.15556|-78.92972|0
El Pitirre|Ciego de Ávila|22.11012|-78.82926|0
El Piñal|Ciego de Ávila|22.03333|-78.73333|0
El Porvenir|Ciego de Ávila|22.03707|-78.66527|0
El Porvenir|Ciego de Ávila|21.91667|-78.66667|0
El Progreso|Ciego de Ávila|21.79827|-78.50059|0
El Progreso|Ciego de Ávila|21.75889|-78.82917|0
El Purial|Ciego de Ávila|22.13988|-78.98695|0
El Purial|Ciego de Ávila|21.91275|-78.71439|0
El Quemado|Ciego de Ávila|22.06543|-78.62894|0
El Recreo|Ciego de Ávila|21.90722|-78.66667|0
El Rosario|Ciego de Ávila|21.87639|-78.41417|0
El Salado|Ciego de Ávila|22.24098|-78.59657|0
El Salvial|Ciego de Ávila|21.66667|-78.51667|0
El Serrucho|Ciego de Ávila|22.08118|-78.94876|0
El Sitio|Ciego de Ávila|22.06667|-78.66667|0
El Socorro|Ciego de Ávila|22.21667|-78.4|0
El Socorro|Ciego de Ávila|21.8|-78.68333|0
El Socorro|Ciego de Ávila|21.8109|-78.68289|0
El Triunfo|Ciego de Ávila|21.7|-78.75|0
El Uno|Ciego de Ávila|21.77639|-78.90611|0
El Vivero|Ciego de Ávila|21.81007|-78.77557|0
El Way|Ciego de Ávila|21.7042|-78.63433|0
El Yarual|Ciego de Ávila|22.04571|-78.20026|0
Embarcadero|Ciego de Ávila|22.14014|-78.62428|0
Embarcadero Jigüey|Ciego de Ávila|22.13333|-78.23333|0
Embarcadero Santa Gertrudis|Ciego de Ávila|22.15|-78.3|0
Enriqueta|Ciego de Ávila|22.05047|-78.33872|0
Ensilú|Ciego de Ávila|21.75391|-78.41239|0
Entronque de Velazco|Ciego de Ávila|21.92073|-78.39583|0
Esperanza|Ciego de Ávila|22.16667|-78.9|0
Estancia del Monte|Ciego de Ávila|22.15|-79.01667|0
Eva|Ciego de Ávila|21.86667|-78.61667|0
Fabal|Ciego de Ávila|22.08816|-78.39686|0
Falla|Ciego de Ávila|22.17091|-78.78589|0
Felicia|Ciego de Ávila|22.05|-78.68333|0
Finca del Media|Ciego de Ávila|22.10069|-78.61535|0
Florencia|Ciego de Ávila|22.14594|-78.97221|19811
Florinda|Ciego de Ávila|21.7|-78.66667|0
Fraxeda|Ciego de Ávila|21.75|-78.68333|0
Frutero|Ciego de Ávila|21.73333|-78.58333|0
Galán|Ciego de Ávila|21.79389|-78.78361|0
Galán Tres|Ciego de Ávila|22.12787|-78.43178|0
Gaspar|Ciego de Ávila|21.73956|-78.54449|0
Gato Prieto|Ciego de Ávila|21.67434|-78.8524|0
General Sugar|Ciego de Ávila|21.7|-78.58333|0
Gloriosa Dos|Ciego de Ávila|21.76992|-78.57649|0
Granados|Ciego de Ávila|21.83707|-78.59889|0
Grego|Ciego de Ávila|21.88079|-78.76165|0
Grúa Nueva|Ciego de Ávila|21.91471|-78.45719|0
Guadalupe|Ciego de Ávila|22.09757|-78.95722|0
Guanales|Ciego de Ávila|21.62723|-78.5801|0
Guanito|Ciego de Ávila|22.02542|-78.7261|0
Guano Alto|Ciego de Ávila|22.02987|-78.68165|0
Guaranal|Ciego de Ávila|22.12762|-79.01828|0
Guayacanes|Ciego de Ávila|21.88025|-78.93619|0
Guillet|Ciego de Ávila|21.93163|-78.74476|0
Gurugú|Ciego de Ávila|21.91039|-78.8715|0
Gutiérrez|Ciego de Ávila|21.70283|-78.64044|0
Habana|Ciego de Ávila|22.25082|-78.91105|0
Hato Potrero|Ciego de Ávila|21.74124|-78.55271|0
Hato Viejo|Ciego de Ávila|22.23924|-78.60632|0
Hendricksen|Ciego de Ávila|21.79917|-78.26972|0
Herederos de Modesto Iznaga|Ciego de Ávila|21.71528|-78.98194|0
Hipólito Delgado|Ciego de Ávila|22.07366|-78.98248|0
Holguinero|Ciego de Ávila|21.78821|-78.65965|0
Hoyo Corojo|Ciego de Ávila|22.05|-78.58333|0
Hoyo La Palma|Ciego de Ávila|21.76752|-78.95025|0
Hoyo de Caimán|Ciego de Ávila|21.68384|-78.7488|0
Hoyo de la Palma|Ciego de Ávila|21.99586|-78.701|0
Hungría|Ciego de Ávila|21.88585|-78.28281|0
Ignacio Agramonte|Ciego de Ávila|22.01488|-78.59358|0
Ilusión|Ciego de Ávila|22.01774|-78.62034|0
Isela Vieja|Ciego de Ávila|21.62494|-78.55409|0
Jacínta|Ciego de Ávila|21.85977|-78.65047|0
Jagüeyal|Ciego de Ávila|21.71703|-78.73302|0
Jarocuma|Ciego de Ávila|21.99296|-78.30514|0
Jicotea|Ciego de Ávila|21.88135|-78.86256|0
Jiquimal|Ciego de Ávila|21.71958|-78.65498|0
Josefa|Ciego de Ávila|21.78333|-78.65|0
Josefa|Ciego de Ávila|21.77|-78.89722|0
Josefina|Ciego de Ávila|21.75|-78.75361|0
Josefina|Ciego de Ávila|21.9675|-78.38806|0
José García|Ciego de Ávila|21.62193|-78.5392|0
José Juana|Ciego de Ávila|21.95|-78.6|0
José Luis Tassende|Ciego de Ávila|22.07063|-78.69683|0
Juan Díaz|Ciego de Ávila|21.61667|-78.51667|0
Juan Weiss|Ciego de Ávila|21.775|-79.05833|0
Julito|Ciego de Ávila|22.1803|-78.76632|0
Júcaro|Ciego de Ávila|21.62203|-78.853|0
Kindelán|Ciego de Ávila|21.92047|-78.3915|0
Kindelán|Ciego de Ávila|21.92064|-78.39127|0
La Aguadita|Ciego de Ávila|21.91|-78.78972|0
La Agustín|Ciego de Ávila|21.96667|-78.78333|0
La Americana|Ciego de Ávila|21.7379|-78.77344|0
La América|Ciego de Ávila|21.7103|-78.55132|0
La América|Ciego de Ávila|21.79333|-79.05787|0
La Angelina|Ciego de Ávila|21.89722|-79.02222|0
La Angelita|Ciego de Ávila|21.67079|-78.54937|0
La Armenia|Ciego de Ávila|22.11041|-78.92182|0
La Asunción|Ciego de Ávila|21.81111|-78.95667|0
La Aurora|Ciego de Ávila|21.83333|-78.65|0
La Aurora|Ciego de Ávila|21.99546|-78.94863|0
La Aurora|Ciego de Ávila|21.82286|-78.66087|0
La Berrenda|Ciego de Ávila|21.75444|-79.02861|0
La Cabera|Ciego de Ávila|21.93126|-78.58011|0
La Cabrera|Ciego de Ávila|21.83039|-78.99983|0
La Cadena|Ciego de Ávila|22.07797|-78.97449|0
La Calera|Ciego de Ávila|21.9|-78.63333|0
La Caleraro|Ciego de Ávila|21.87833|-78.96028|0
La Candelaria|Ciego de Ávila|22.07611|-78.75333|0
La Cantera|Ciego de Ávila|21.73822|-78.5076|0
La Caoba|Ciego de Ávila|22.06159|-78.56687|0
La Caoba|Ciego de Ávila|21.72779|-78.83174|0
La Caridad|Ciego de Ávila|21.98333|-78.73333|0
La Caridad|Ciego de Ávila|21.89396|-78.92135|0
La Caridad|Ciego de Ávila|21.89423|-78.92262|0
La Carolina|Ciego de Ávila|21.77076|-78.79417|0
La Carrera|Ciego de Ávila|21.84089|-78.5483|0
La Cañada|Ciego de Ávila|22.1938|-78.98469|0
La Ceiba|Ciego de Ávila|22.06921|-78.54021|0
La Celia|Ciego de Ávila|21.6925|-78.80472|0
La Cieneguita|Ciego de Ávila|21.98306|-78.8475|0
La Cinco|Ciego de Ávila|22.0587|-78.26106|0
La Clementina|Ciego de Ávila|21.87953|-78.55611|0
La Colonia|Ciego de Ávila|21.75|-78.6|0
La Concepción|Ciego de Ávila|21.8|-78.68333|0
La Constancia|Ciego de Ávila|22.33333|-78.83333|0
La Corona|Ciego de Ávila|22.07944|-78.84111|0
La Cotorra|Ciego de Ávila|21.82861|-78.42389|0
La Cruz|Ciego de Ávila|21.96667|-78.61667|0
La Cuba|Ciego de Ávila|21.71667|-78.53333|0
La Cuba|Ciego de Ávila|21.87844|-78.58872|0
La Cubanita|Ciego de Ávila|21.90365|-78.56595|0
La Curva|Ciego de Ávila|21.93508|-78.74194|0
La Curva|Ciego de Ávila|21.88152|-78.9887|0
La Deseada|Ciego de Ávila|21.95234|-78.78176|0
La Diecinueve|Ciego de Ávila|22.08467|-78.81493|0
La División|Ciego de Ávila|21.93855|-79.0436|0
La Echemendía|Ciego de Ávila|21.72167|-78.93833|0
La Eduviges|Ciego de Ávila|21.70004|-78.88866|0
La Esperanza|Ciego de Ávila|22.045|-78.87194|0
La Esperanza|Ciego de Ávila|22.03333|-78.4|0
La Esperanza|Ciego de Ávila|22.10573|-78.57836|0
La Esperanza|Ciego de Ávila|22.00271|-78.6686|0
La Estancia|Ciego de Ávila|22.1|-78.61667|0
La Estancita|Ciego de Ávila|22.03671|-78.63895|0
La Estrechez del Cedro|Ciego de Ávila|22.01205|-78.86807|0
La Estrella|Ciego de Ávila|21.95|-78.68333|0
La Estrella|Ciego de Ávila|21.88194|-79.01194|0
La Estrella|Ciego de Ávila|21.88944|-79.01639|0
La Fe|Ciego de Ávila|21.74028|-78.94111|0
La Felicidad|Ciego de Ávila|22.06667|-78.73333|0
La Felicidad|Ciego de Ávila|21.93333|-78.63333|0
La Felicidad|Ciego de Ávila|21.9325|-78.86889|0
La Fidelina|Ciego de Ávila|21.99113|-78.92842|0
La Fidelina|Ciego de Ávila|22.00622|-78.81943|0
La Fidelina|Ciego de Ávila|22.05585|-78.95225|0
La Francia|Ciego de Ávila|21.82694|-78.49694|0
La Francisca|Ciego de Ávila|22.07633|-78.99374|0
La Gallería|Ciego de Ávila|22.17498|-78.93775|0
La Garita|Ciego de Ávila|22.11923|-78.51566|0
La Georgina|Ciego de Ávila|21.93862|-78.45247|0
La Gloria|Ciego de Ávila|22.01667|-78.65|0
La Gloria|Ciego de Ávila|21.82337|-78.68679|0
La Gloria|Ciego de Ávila|21.83333|-78.55|0
La Gloria|Ciego de Ávila|21.79374|-78.20216|0
La Gloria|Ciego de Ávila|21.83944|-78.30083|0
La Gloria|Ciego de Ávila|21.75576|-78.70792|0
La Gloria|Ciego de Ávila|21.78984|-78.97517|0
La Gloria|Ciego de Ávila|21.75633|-78.70684|0
La Gloriosa|Ciego de Ávila|21.77662|-78.57366|0
La Gorra|Ciego de Ávila|21.86444|-78.76|0
La Graciela|Ciego de Ávila|21.7063|-78.67918|0
La Granja|Ciego de Ávila|22.2008|-78.87492|0
La Gratitud|Ciego de Ávila|21.88591|-78.99401|0
La Grúa|Ciego de Ávila|21.74409|-78.78508|0
La Güira|Ciego de Ávila|21.73469|-78.60941|0
La Herradura|Ciego de Ávila|21.9|-78.53333|0
La Isabelita|Ciego de Ávila|22.03665|-78.32275|0
La Isidora|Ciego de Ávila|21.72348|-78.89102|0
La Jaula|Ciego de Ávila|22.1|-78.36667|0
La Jicotea|Ciego de Ávila|22.06667|-78.53333|0
La Jocuma|Ciego de Ávila|21.94422|-78.81433|0
La Jocuma|Ciego de Ávila|21.89118|-78.98938|0
La Josefa|Ciego de Ávila|21.77421|-78.66691|0
La Josefina|Ciego de Ávila|22.0025|-78.94167|0
La Josefina|Ciego de Ávila|21.8953|-78.87017|0
La Juana|Ciego de Ávila|22.09801|-78.98982|0
La Juanita|Ciego de Ávila|21.85139|-78.96583|0
La Juanita|Ciego de Ávila|22.02891|-78.69446|0
La Julia|Ciego de Ávila|21.98549|-78.89504|0
La Jíbara|Ciego de Ávila|21.70889|-79.05556|0
La Libertad|Ciego de Ávila|21.89361|-78.48778|0
La Lilita|Ciego de Ávila|21.72458|-78.7041|0
La Loma|Ciego de Ávila|22.07777|-78.48354|0
La Loma|Ciego de Ávila|21.87389|-78.47627|0
La Loma|Ciego de Ávila|21.72294|-78.47196|0
La Loma|Ciego de Ávila|22.27864|-78.5483|0
La Loma|Ciego de Ávila|21.73171|-79.08961|0
La Lucha|Ciego de Ávila|21.88333|-78.6|0
La Lucía|Ciego de Ávila|21.90947|-78.55185|0
La Manchurria|Ciego de Ávila|21.90599|-79.00878|0
La Margarita|Ciego de Ávila|21.87889|-78.80889|0
La Margarita|Ciego de Ávila|21.81667|-78.7|0
La María|Ciego de Ávila|21.98333|-78.81667|0
La María|Ciego de Ávila|21.73333|-78.68333|0
La Melonera|Ciego de Ávila|22.18097|-78.96117|0
La Mía|Ciego de Ávila|22.18333|-78.98333|0
La Navarra|Ciego de Ávila|21.82442|-78.65127|0
La Nenita|Ciego de Ávila|22.20691|-79.00088|0
La Nueve|Ciego de Ávila|22.03316|-78.12823|0
La Ofelia|Ciego de Ávila|21.72878|-78.88172|0
La Ofelia|Ciego de Ávila|21.72917|-78.88083|0
La Ofelia|Ciego de Ávila|21.83966|-78.25667|0
La Ofelia|Ciego de Ávila|21.62811|-78.6011|0
La Onelia|Ciego de Ávila|21.85194|-78.92472|0
La Palma|Ciego de Ávila|22.19098|-78.98885|0
La Palma|Ciego de Ávila|21.8|-78.66667|0
La Palma|Ciego de Ávila|21.75722|-78.95|0
La Palma|Ciego de Ávila|22.08333|-78.53333|0
La Palma|Ciego de Ávila|21.7215|-79.04972|0
La Palma|Ciego de Ávila|21.64639|-78.88056|0
La Palma|Ciego de Ávila|21.67007|-78.52567|0
La Pastora|Ciego de Ávila|21.73444|-79.03|0
La Pastora|Ciego de Ávila|21.81417|-78.44056|0
La Paulina|Ciego de Ávila|21.91698|-78.4214|0
La Paz|Ciego de Ávila|21.89955|-78.66778|0
La Paz|Ciego de Ávila|21.9003|-78.73996|0
La Pedrera|Ciego de Ávila|22.15557|-78.79553|0
La Pelona|Ciego de Ávila|22.08333|-78.53333|0
La Pendejera|Ciego de Ávila|21.79861|-78.99472|0
La Pica Pica|Ciego de Ávila|22.18364|-78.95805|0
La Pollera|Ciego de Ávila|21.9011|-78.9245|0
La Pollera|Ciego de Ávila|21.85995|-78.72351|0
La Purísima|Ciego de Ávila|21.94488|-78.52732|0
La Rabina|Ciego de Ávila|22.10167|-78.87083|0
La Rabona|Ciego de Ávila|21.82417|-78.85389|0
La Ramona|Ciego de Ávila|22.26556|-78.91528|0
La Rea|Ciego de Ávila|21.97113|-78.31834|0
La Reforma|Ciego de Ávila|22.10637|-78.65773|0
La Revoltosa|Ciego de Ávila|21.8652|-78.51504|0
La Rodaja|Ciego de Ávila|21.87147|-78.71711|0
La Rosa|Ciego de Ávila|22.09389|-78.55686|0
La Rosa|Ciego de Ávila|21.95|-78.88333|0
La Rosita|Ciego de Ávila|21.95484|-78.88237|0
La Sarah|Ciego de Ávila|21.73|-78.67722|0
La Serafina|Ciego de Ávila|21.74028|-79.02444|0
La Serrana|Ciego de Ávila|22.07497|-78.5332|0
La Sofia|Ciego de Ávila|22.07596|-78.79899|0
La Solapa|Ciego de Ávila|21.80319|-78.44714|0
La Susana|Ciego de Ávila|21.68353|-78.93216|0
La Tasajera|Ciego de Ávila|21.78333|-78.71667|0
La Teresa|Ciego de Ávila|22.21028|-78.78028|0
La Teresa|Ciego de Ávila|21.72721|-78.97922|0
La Teresa|Ciego de Ávila|22.07017|-78.60042|0
La Teresita|Ciego de Ávila|21.9338|-79.02339|0
La Tinaja|Ciego de Ávila|21.76083|-79.11083|0
La Tinaja|Ciego de Ávila|21.75083|-79.11028|0
La Torre|Ciego de Ávila|21.69911|-78.67677|0
La Trampa|Ciego de Ávila|22.15899|-78.99318|0
La Treinta|Ciego de Ávila|21.98146|-78.21297|0
La Trescientos Tres|Ciego de Ávila|22.02988|-78.23217|0
La Trinidad|Ciego de Ávila|22.03333|-78.6|0
La Trocha|Ciego de Ávila|21.71686|-78.80557|0
La Trocha|Ciego de Ávila|21.9597|-78.64914|0
La Unión|Ciego de Ávila|21.8|-78.65|0
La Unión|Ciego de Ávila|21.84397|-79.00534|0
La Vallita|Ciego de Ávila|21.89917|-78.75953|0
La Vega|Ciego de Ávila|22.07113|-78.9943|0
La Veintidós|Ciego de Ávila|22.07418|-78.4111|0
La Veintinueve|Ciego de Ávila|21.97257|-78.22312|0
La Veintisiete|Ciego de Ávila|21.95165|-78.45515|0
La Veintiuno|Ciego de Ávila|22.07435|-78.37708|0
La Victoria|Ciego de Ávila|21.9525|-78.86639|0
La Victoria|Ciego de Ávila|21.88192|-78.46997|0
La Victoria|Ciego de Ávila|21.82038|-78.96814|0
La Vigía|Ciego de Ávila|21.91639|-78.79167|0
La Yamagüita|Ciego de Ávila|22.05|-78.65|0
La Yaya|Ciego de Ávila|21.78264|-78.59361|0
Laguna Larga|Ciego de Ávila|21.94634|-78.30074|0
Laguna Vieja|Ciego de Ávila|21.88333|-78.7|0
Laguna de Guano|Ciego de Ávila|21.85146|-78.44882|0
Laguna del Jiguí|Ciego de Ávila|22.05|-78.61667|0
Lango López|Ciego de Ávila|21.85342|-78.54183|0
Las Alegrías|Ciego de Ávila|22.01667|-78.6|0
Las Cabezadas|Ciego de Ávila|22.07025|-78.80651|0
Las Carolinas|Ciego de Ávila|21.77944|-78.79639|0
Las Casitas|Ciego de Ávila|21.88333|-79.0|0
Las Cejas|Ciego de Ávila|22.10283|-78.67276|0
Las Charcas|Ciego de Ávila|22.13333|-78.66667|0
Las Coloradas|Ciego de Ávila|21.88396|-78.88206|0
Las Cuarenta|Ciego de Ávila|21.93774|-78.63177|0
Las Cuevas|Ciego de Ávila|22.08917|-78.845|0
Las Cuevas|Ciego de Ávila|22.09333|-78.86139|0
Las Delicias|Ciego de Ávila|21.935|-78.97333|0
Las Grullas|Ciego de Ávila|22.01535|-78.8749|0
Las Grullas|Ciego de Ávila|21.92472|-78.97861|0
Las Grullas|Ciego de Ávila|21.8975|-78.97722|0
Las Llanadas|Ciego de Ávila|21.94564|-78.49091|0
Las Llaves|Ciego de Ávila|22.09979|-78.4917|0
Las Lometas|Ciego de Ávila|22.13333|-78.91667|0
Las Mangas|Ciego de Ávila|22.16132|-78.79772|0
Las Margaritas|Ciego de Ávila|22.12187|-78.88559|0
Las Marías|Ciego de Ávila|22.09329|-78.92949|0
Las Marías|Ciego de Ávila|21.84169|-78.99584|0
Las Marías|Ciego de Ávila|21.93158|-78.53774|0
Las Mercedes|Ciego de Ávila|21.8801|-78.87481|0
Las Mercedes|Ciego de Ávila|21.8282|-78.64904|0
Las Mercedes|Ciego de Ávila|21.67769|-78.55648|0
Las Minas|Ciego de Ávila|21.93729|-78.77759|0
Las Nuevas|Ciego de Ávila|22.11667|-78.63333|0
Las Palmas|Ciego de Ávila|21.85861|-78.78028|0
Las Pojas|Ciego de Ávila|22.10473|-78.93528|0
Las Trozas|Ciego de Ávila|21.83635|-79.05037|0
Las Veinte|Ciego de Ávila|21.62749|-78.5797|0
Laura|Ciego de Ávila|21.71667|-78.8|0
Lenin|Ciego de Ávila|21.92402|-78.76024|0
Leonor|Ciego de Ávila|21.9039|-78.73527|0
Libertad|Ciego de Ávila|22.30794|-78.9012|0
Liborio|Ciego de Ávila|22.02639|-78.37385|0
Limones Orellanes|Ciego de Ávila|21.87419|-79.0173|0
Limones Palmero|Ciego de Ávila|21.75264|-79.08002|0
Limones Palmeros|Ciego de Ávila|21.75267|-79.08055|0
Limpiones|Ciego de Ávila|21.9889|-78.76487|0
Limpios Grandes|Ciego de Ávila|22.1391|-79.02797|0
Lola|Ciego de Ávila|21.65417|-78.94306|0
Loma Ciega|Ciego de Ávila|22.12609|-78.63629|0
Loma La Carolina|Ciego de Ávila|21.91123|-78.66796|0
Loma de Cauto|Ciego de Ávila|22.04369|-78.15806|0
Los Amparos|Ciego de Ávila|21.74439|-78.85159|0
Los Barriles|Ciego de Ávila|22.14245|-78.91284|0
Los Burgones|Ciego de Ávila|21.89885|-78.47937|0
Los Dolores|Ciego de Ávila|21.90167|-78.79361|0
Los González|Ciego de Ávila|21.87844|-78.5056|0
Los Guanos|Ciego de Ávila|22.12232|-78.70368|0
Los Hoyitos|Ciego de Ávila|21.97361|-78.47|0
Los Hoyos|Ciego de Ávila|21.90543|-78.9508|0
Los Leones|Ciego de Ávila|21.8617|-78.5255|0
Los Mangos|Ciego de Ávila|21.84556|-78.46583|0
Los Milagros|Ciego de Ávila|21.69655|-78.82188|0
Los Murciélagos|Ciego de Ávila|22.15|-78.66667|0
Los Naranjos|Ciego de Ávila|22.05375|-78.77238|0
Los Negros|Ciego de Ávila|21.73307|-78.95365|0
Los Perros|Ciego de Ávila|22.35111|-78.88054|0
Los Rusos|Ciego de Ávila|21.9272|-79.00906|0
Los Sitios|Ciego de Ávila|21.87509|-78.281|0
Los Ángeles|Ciego de Ávila|21.88667|-78.45472|0
Lote Diecinueve|Ciego de Ávila|21.6925|-78.4075|0
Lowrey|Ciego de Ávila|22.15243|-79.01633|0
Lugones|Ciego de Ávila|22.01245|-78.32674|0
Luis Palmero|Ciego de Ávila|21.71583|-79.08639|0
Luisa María|Ciego de Ávila|21.8|-78.73333|0
Lázaro López|Ciego de Ávila|21.95312|-78.86436|0
Mabuya|Ciego de Ávila|22.19795|-78.97791|0
Macagual|Ciego de Ávila|22.28333|-78.91667|0
Majagua|Ciego de Ávila|21.91748|-79.00336|0
Malezal|Ciego de Ávila|21.9684|-78.45603|0
Malezal Cuatro|Ciego de Ávila|21.96262|-78.47033|0
Malezal Dos|Ciego de Ávila|21.96728|-78.44174|0
Mamey|Ciego de Ávila|22.01257|-78.31714|0
Mamonal|Ciego de Ávila|21.95893|-78.89398|0
Manatí|Ciego de Ávila|21.63727|-78.60956|0
Manatí|Ciego de Ávila|22.24582|-78.47929|0
Mancilla|Ciego de Ávila|21.95861|-78.91667|0
Mango Hediondo|Ciego de Ávila|22.05|-78.71667|0
Manguito|Ciego de Ávila|21.99268|-78.71678|0
Manguito|Ciego de Ávila|21.99198|-78.717|0
Manguitos|Ciego de Ávila|21.66667|-78.63333|0
Manolín|Ciego de Ávila|22.03713|-78.15209|0
Manquitos|Ciego de Ávila|21.66667|-78.61667|0
Marbella|Ciego de Ávila|22.087|-78.39815|0
Marroquí|Ciego de Ávila|22.04205|-78.91949|0
María|Ciego de Ávila|21.96667|-78.31667|0
María|Ciego de Ávila|22.21|-79.02056|0
María Luisa|Ciego de Ávila|21.74966|-78.62278|0
María Teresa|Ciego de Ávila|21.7925|-78.9925|0
Matadero|Ciego de Ávila|21.62694|-78.85583|0
Mazamorra|Ciego de Ávila|22.08333|-78.6|0
Mederos|Ciego de Ávila|21.7575|-78.78028|0
Meloncito|Ciego de Ávila|21.74132|-78.95636|0
Mercedes|Ciego de Ávila|21.69639|-78.96222|0
Mestre|Ciego de Ávila|21.80482|-78.15134|0
Mexicano|Ciego de Ávila|21.93801|-78.67796|0
Mina Dos|Ciego de Ávila|21.93694|-78.79889|0
Miraflores|Ciego de Ávila|21.96124|-78.27411|0
Miraflores Nuevo|Ciego de Ávila|21.96109|-78.27459|0
Mirta|Ciego de Ávila|21.99205|-78.56511|0
Misericordia|Ciego de Ávila|21.73333|-78.63333|0
Modesto Reyes|Ciego de Ávila|21.88261|-78.69695|0
Montada|Ciego de Ávila|21.90444|-78.34|0
Monte|Ciego de Ávila|21.77871|-78.24385|0
Monte Malo|Ciego de Ávila|22.09727|-78.25263|0
Monteagudo|Ciego de Ávila|21.73333|-78.65|0
Montería|Ciego de Ávila|21.73333|-78.68333|0
Moratoria|Ciego de Ávila|21.98417|-78.3425|0
Moreno|Ciego de Ávila|21.96392|-78.65858|0
Morris|Ciego de Ávila|22.26667|-78.88333|0
Morón|Ciego de Ávila|22.10881|-78.62685|66060
Moscú|Ciego de Ávila|21.85089|-78.65092|0
Moya|Ciego de Ávila|21.80111|-78.91944|0
Muñiz|Ciego de Ávila|22.10268|-78.34793|0
Mártires de Barbados|Ciego de Ávila|22.18155|-78.87599|0
Mártires del Granma|Ciego de Ávila|22.1051|-78.6767|0
Máximo Gómez|Ciego de Ávila|22.38474|-78.78134|0
Narcisa|Ciego de Ávila|21.85667|-78.99194|0
Natividad|Ciego de Ávila|21.73222|-78.955|0
Nauyú|Ciego de Ávila|22.16667|-78.81667|0
Nelly|Ciego de Ávila|22.21718|-78.92084|0
Nogrua|Ciego de Ávila|22.00151|-78.39169|0
Nueva Dos|Ciego de Ávila|21.6844|-79.08541|0
Nueve de Abril|Ciego de Ávila|21.87373|-78.76868|0
Número Sesenta y Ocho|Ciego de Ávila|21.96056|-78.275|0
Número Uno|Ciego de Ávila|21.86389|-78.82352|0
Ognara|Ciego de Ávila|21.88835|-78.3824|0
Ojo de Agua|Ciego de Ávila|22.06667|-78.53333|0
Ojo de Agua|Ciego de Ávila|22.11667|-78.56667|0
Oriental|Ciego de Ávila|22.31415|-78.88054|0
Oriente|Ciego de Ávila|21.93333|-78.66667|0
Orlando González|Ciego de Ávila|21.86362|-78.98993|0
Pablo|Ciego de Ávila|21.79778|-78.42111|0
Pablo|Ciego de Ávila|21.8113|-78.42184|0
Pablo Pelegrín Silva|Ciego de Ávila|21.9814|-78.24162|0
Pachi|Ciego de Ávila|21.75|-78.56667|0
Pachi Dos|Ciego de Ávila|21.74711|-78.57071|0
Pachi Tres|Ciego de Ávila|21.72559|-78.56475|0
Palizada|Ciego de Ávila|21.95868|-78.68045|0
Palma|Ciego de Ávila|22.13964|-78.95563|0
Palma|Ciego de Ávila|22.19905|-78.82376|0
Palma Mocha|Ciego de Ávila|21.78159|-78.90801|0
Palma Sola|Ciego de Ávila|22.09306|-78.79972|0
Palmar|Ciego de Ávila|21.86861|-78.95083|0
Palmarito|Ciego de Ávila|22.0|-78.66667|0
Palmarito|Ciego de Ávila|21.71646|-79.0315|0
Palmitas de Jagüey|Ciego de Ávila|22.005|-78.88929|0
Palo Gordo|Ciego de Ávila|21.96095|-78.57792|0
Paso Real|Ciego de Ávila|22.20834|-79.01832|0
Patria|Ciego de Ávila|22.00164|-78.91619|0
Patria|Ciego de Ávila|22.08358|-78.60769|0
Patria o Muerte|Ciego de Ávila|21.94903|-78.96495|0
Pedro Ballester|Ciego de Ávila|21.91904|-78.31966|0
Peonía|Ciego de Ávila|22.12476|-78.66821|0
Pesquería|Ciego de Ávila|21.87012|-78.50208|0
Piedra|Ciego de Ávila|22.1803|-78.95309|0
Pilar|Ciego de Ávila|21.7269|-78.53797|0
Pimentel|Ciego de Ávila|22.0|-78.66667|0
Pina|Ciego de Ávila|22.01064|-78.70951|0
Pitajones|Ciego de Ávila|21.81798|-78.8448|0
Piñi|Ciego de Ávila|21.85|-78.63333|0
Plan Piña|Ciego de Ávila|21.80007|-78.78373|0
Playa de Cunagua|Ciego de Ávila|22.17322|-78.30693|0
Poblado Punta Alegre|Ciego de Ávila|22.245|-78.79056|0
Portada Espinosa|Ciego de Ávila|22.17565|-78.92849|0
Portilla|Ciego de Ávila|21.78861|-78.98083|0
Porvenir|Ciego de Ávila|21.99|-78.76333|0
Potrero Abajo|Ciego de Ávila|21.66076|-78.84635|0
Poveda|Ciego de Ávila|21.73137|-78.6215|0
Poveda Dos|Ciego de Ávila|21.72346|-78.62498|0
Pozo Azul|Ciego de Ávila|22.16667|-78.93333|0
Pozo Azul|Ciego de Ávila|21.95333|-78.83694|0
Pozo Brujo|Ciego de Ávila|22.05|-78.68333|0
Pozo Dulce|Ciego de Ávila|22.35557|-78.79322|0
Prieto|Ciego de Ávila|21.72726|-78.1544|0
Primera Subida de Nigua|Ciego de Ávila|22.01667|-78.13333|0
Primero de Enero|Ciego de Ávila|21.9455|-78.42853|17934
Primero de Enero|Ciego de Ávila|22.00511|-78.8896|0
Protesta de Baraguá|Ciego de Ávila|21.84311|-78.36025|0
Príncipe|Ciego de Ávila|21.9|-78.71667|0
Pueblo Nuevo|Ciego de Ávila|21.67484|-78.88847|0
Pueblo Nuevo|Ciego de Ávila|21.66528|-78.87417|0
Pueblo Nuevo de San Diego|Ciego de Ávila|21.61889|-78.54887|0
Pueblo Punta Alegre|Ciego de Ávila|22.37972|-78.81889|0
Pulido|Ciego de Ávila|21.95444|-78.47972|0
Punta Alegre|Ciego de Ávila|22.37944|-78.81361|0
Purgatorio|Ciego de Ávila|22.07694|-78.9725|0
Purificación|Ciego de Ávila|21.65669|-78.60702|0
Quemado Nuevo|Ciego de Ávila|21.85|-78.85|0
Ramblazo|Ciego de Ávila|22.21861|-78.85806|0
Ramón Domínguez de la Peña|Ciego de Ávila|21.70595|-78.84285|0
Rancho Alegre|Ciego de Ávila|21.68333|-78.68333|0
Ranchuelo|Ciego de Ávila|22.13864|-78.73228|0
Raquel|Ciego de Ávila|21.88111|-78.77667|0
Raquel|Ciego de Ávila|21.86361|-78.28806|0
Rasco|Ciego de Ávila|21.71645|-78.91742|0
Raúl Martínez|Ciego de Ávila|21.78944|-78.84|0
Rensolí|Ciego de Ávila|21.9899|-78.67972|0
Revolución de Octubre|Ciego de Ávila|21.85905|-78.5585|0
Rigoberto Pérez|Ciego de Ávila|22.19872|-78.86423|0
Rinconada|Ciego de Ávila|22.07851|-78.44447|0
Rincones|Ciego de Ávila|21.86833|-79.015|0
Rivero Dos|Ciego de Ávila|22.36629|-78.88549|0
Roberto Carvajal|Ciego de Ávila|22.10697|-78.92752|0
Rojas Salinas|Ciego de Ávila|21.85355|-78.53561|0
Romanillo|Ciego de Ávila|22.06667|-78.7|0
Romañach|Ciego de Ávila|21.67111|-78.865|0
Ruano|Ciego de Ávila|22.13306|-78.82825|0
Ruspoli|Ciego de Ávila|21.92078|-78.7521|0
Río Grande|Ciego de Ávila|21.95136|-78.95776|0
Sabana de la Trinidad|Ciego de Ávila|22.01667|-78.58333|0
Sabana del Medio|Ciego de Ávila|22.16107|-78.76737|0
Sabanas Nuevas|Ciego de Ávila|21.77852|-78.44564|0
Sabanilla|Ciego de Ávila|21.88333|-78.56667|0
Sabanita|Ciego de Ávila|21.91741|-78.38066|0
Sabicú|Ciego de Ávila|21.91237|-78.35977|0
Sabicú Dos|Ciego de Ávila|21.89701|-78.35942|0
Sabino Pupo|Ciego de Ávila|21.67898|-78.62868|0
Saladrigas|Ciego de Ávila|22.07228|-78.58278|0
Salsipuedes|Ciego de Ávila|21.98485|-78.48571|0
Salsipuedes|Ciego de Ávila|21.99316|-78.77468|0
San Agustín|Ciego de Ávila|22.08333|-78.51667|0
San Agustín|Ciego de Ávila|21.659|-78.566|0
San Agustín del Zapote|Ciego de Ávila|22.18333|-78.9|0
San Alberto|Ciego de Ávila|21.97073|-78.55482|0
San Alonso|Ciego de Ávila|21.89528|-78.92556|0
San Andrés|Ciego de Ávila|21.77194|-78.86361|0
San Andrés|Ciego de Ávila|21.73833|-78.83528|0
San Antonio|Ciego de Ávila|22.06667|-78.55|0
San Antonio|Ciego de Ávila|21.73994|-78.9453|0
San Antonio|Ciego de Ávila|21.99486|-78.6504|0
San Antonio|Ciego de Ávila|21.79472|-78.28028|0
San Antonio|Ciego de Ávila|22.00481|-78.38823|0
San Antonio|Ciego de Ávila|21.87433|-78.42852|0
San Atanasio|Ciego de Ávila|22.05604|-78.89376|0
San Cayetano|Ciego de Ávila|22.29323|-78.88373|0
San Cristóbal|Ciego de Ávila|21.96278|-78.85222|0
San Diego|Ciego de Ávila|21.82143|-78.761|0
San Diego|Ciego de Ávila|21.61927|-78.54884|0
San Diego|Ciego de Ávila|21.86194|-78.36028|0
San Esteban|Ciego de Ávila|21.8675|-78.45583|0
San Esteban|Ciego de Ávila|22.04338|-78.54046|0
San Fancisco de la Luna|Ciego de Ávila|21.81375|-78.7015|0
San Felipe|Ciego de Ávila|22.03049|-78.68147|0
San Fernando|Ciego de Ávila|22.16667|-78.6|0
San Fernando|Ciego de Ávila|21.67012|-78.46831|0
San Francisco|Ciego de Ávila|21.91667|-78.26667|0
San Francisco|Ciego de Ávila|21.70833|-79.03167|0
San Francisco|Ciego de Ávila|21.8796|-78.6484|0
San Francisco|Ciego de Ávila|21.90806|-78.86444|0
San Francisco|Ciego de Ávila|21.68698|-78.61451|0
San Francisco|Ciego de Ávila|21.80646|-78.77641|0
San Francisco de la Rosa|Ciego de Ávila|22.05694|-78.99028|0
San Isidro|Ciego de Ávila|21.87139|-78.96139|0
San Isidro|Ciego de Ávila|21.78627|-78.48587|0
San Joaquín|Ciego de Ávila|22.17628|-78.83955|0
San José|Ciego de Ávila|22.09643|-78.93668|0
San José|Ciego de Ávila|21.86667|-78.71667|0
San José|Ciego de Ávila|21.88389|-78.85639|0
San José|Ciego de Ávila|21.81306|-78.4675|0
San Juan|Ciego de Ávila|21.94194|-78.83833|0
San Juan Uno|Ciego de Ávila|22.26291|-78.80714|0
San Lorenzo|Ciego de Ávila|21.85763|-78.73935|0
San Manuel|Ciego de Ávila|21.85694|-79.01833|0
San Martín|Ciego de Ávila|21.88728|-78.39809|0
San Miguel|Ciego de Ávila|22.01667|-78.3|0
San Miguel|Ciego de Ávila|22.10407|-79.03656|0
San Nicolás de Duménigo|Ciego de Ávila|21.78333|-78.51667|0
San Nolasco|Ciego de Ávila|21.76111|-79.02917|0
San Pedro|Ciego de Ávila|22.08417|-78.88222|0
San Pedro|Ciego de Ávila|21.77278|-78.84389|0
San Pedro|Ciego de Ávila|21.65563|-78.5647|0
San Rafael|Ciego de Ávila|22.06667|-78.56667|0
San Rafael|Ciego de Ávila|22.26273|-78.54516|0
San Rafael|Ciego de Ávila|21.6305|-78.607|0
San Ramón|Ciego de Ávila|22.1|-78.56667|0
San Ramón|Ciego de Ávila|21.64138|-78.49562|0
San Vicente|Ciego de Ávila|21.90435|-78.80958|0
Sandino|Ciego de Ávila|22.27166|-78.54545|0
Sanguily|Ciego de Ávila|21.76951|-78.88962|0
Santa Ana|Ciego de Ávila|21.96851|-78.65308|0
Santa Brígida|Ciego de Ávila|21.7508|-79.01155|0
Santa Bárbara|Ciego de Ávila|22.0359|-78.55816|0
Santa Catalina|Ciego de Ávila|22.0|-78.68333|0
Santa Catalina|Ciego de Ávila|21.93333|-78.63333|0
Santa Clarita|Ciego de Ávila|22.17833|-78.89571|0
Santa Elena|Ciego de Ávila|21.8987|-78.72465|0
Santa Elena|Ciego de Ávila|21.79898|-78.63003|0
Santa Fidela|Ciego de Ávila|21.90444|-79.01889|0
Santa Fé|Ciego de Ávila|21.98802|-78.92017|0
Santa Gertrudis|Ciego de Ávila|22.1075|-78.34239|0
Santa Inés|Ciego de Ávila|21.95426|-78.96719|0
Santa Inés|Ciego de Ávila|21.85222|-78.85306|0
Santa Isabel|Ciego de Ávila|22.03333|-78.3|0
Santa Isabel|Ciego de Ávila|21.92833|-78.87972|0
Santa Isabel|Ciego de Ávila|21.98278|-78.24712|0
Santa Lucía|Ciego de Ávila|21.98341|-78.58614|0
Santa Lucía|Ciego de Ávila|21.72972|-79.02472|0
Santa Margarita|Ciego de Ávila|21.88167|-78.82278|0
Santa Mariana|Ciego de Ávila|22.02333|-78.31472|0
Santa María|Ciego de Ávila|21.7|-78.55|0
Santa María|Ciego de Ávila|21.94222|-78.93972|0
Santa Paula|Ciego de Ávila|21.74908|-78.81311|0
Santa Petronila|Ciego de Ávila|21.91556|-78.88056|0
Santa Rita|Ciego de Ávila|21.94528|-78.81417|0
Santa Rita y El Salto|Ciego de Ávila|21.96667|-78.63333|0
Santa Rosa|Ciego de Ávila|21.78667|-79.01472|0
Santa Rosa|Ciego de Ávila|21.90347|-78.49181|0
Santa Rosa La Nueva|Ciego de Ávila|21.90111|-78.49389|0
Santa Rosa la Vieja|Ciego de Ávila|21.93333|-78.51667|0
Santa Rufina|Ciego de Ávila|21.8|-78.66667|0
Santa Sofía|Ciego de Ávila|22.08333|-78.56667|0
Santa Teresa|Ciego de Ávila|21.70256|-78.6242|0
Santa Úrsula|Ciego de Ávila|21.94528|-78.82667|0
Santo Tomás|Ciego de Ávila|21.90673|-78.75518|0
Santo Tomás|Ciego de Ávila|21.67444|-78.85528|0
Santo Tomás de Duménigo|Ciego de Ávila|21.78333|-78.6|0
Sao Barredo|Ciego de Ávila|22.03333|-78.58333|0
Saturnino Aneiro|Ciego de Ávila|22.00776|-78.65415|0
Seis de Ávila|Ciego de Ávila|21.96861|-78.30222|0
Semilla|Ciego de Ávila|21.93938|-78.88265|0
Sierra Alta|Ciego de Ávila|21.86667|-78.58333|0
Sierra Alta|Ciego de Ávila|21.71806|-78.45528|0
Silveira|Ciego de Ávila|21.75235|-78.79954|0
Sitio Molina|Ciego de Ávila|22.12722|-78.83778|0
Sitio Molina|Ciego de Ávila|22.09833|-78.81444|0
Sitio Nuevo|Ciego de Ávila|22.06528|-78.99694|0
Sitio Nuevo|Ciego de Ávila|21.74056|-79.05083|0
Sofía|Ciego de Ávila|21.99743|-78.39072|0
Soledad|Ciego de Ávila|21.71685|-78.84305|0
Soria|Ciego de Ávila|21.89139|-78.35361|0
Suferry|Ciego de Ávila|21.83477|-78.71549|0
Tablones|Ciego de Ávila|21.87698|-78.86885|0
Tamarindo|Ciego de Ávila|22.1168|-78.90698|0
Tres Ceibas|Ciego de Ávila|21.76194|-79.03667|0
Tres Golpes|Ciego de Ávila|21.89634|-78.66646|0
Tres Golpes|Ciego de Ávila|21.67806|-78.91639|0
Tres Hermanas|Ciego de Ávila|21.71667|-79.03194|0
Tres Hermanas|Ciego de Ávila|22.06224|-78.52197|0
Tres Marías|Ciego de Ávila|21.79775|-78.48506|0
Tres Palmitas|Ciego de Ávila|21.73977|-79.05232|0
Trucutú|Ciego de Ávila|21.82378|-78.36296|0
Tuero|Ciego de Ávila|22.08712|-78.64381|0
Tío Pedro|Ciego de Ávila|21.71966|-78.77606|0
Valle|Ciego de Ávila|21.89944|-79.04139|0
Vega|Ciego de Ávila|22.11667|-78.7|0
Vega Grande|Ciego de Ávila|22.2|-78.9|0
Vegas Viejas|Ciego de Ávila|22.31827|-78.88959|0
Veguitas|Ciego de Ávila|22.2805|-78.8872|0
Veintiséis de Julio|Ciego de Ávila|21.87337|-78.49459|0
Vencedora|Ciego de Ávila|21.66667|-78.51667|0
Venezuela|Ciego de Ávila|21.73792|-78.79331|16601
Veracruz de Graso|Ciego de Ávila|21.88878|-78.42682|0
Veracruz de Gómez|Ciego de Ávila|21.89361|-78.4283|0
Vicente|Ciego de Ávila|21.80263|-78.68507|0
Victoria de Girón|Ciego de Ávila|21.89239|-78.38811|0
Vigil|Ciego de Ávila|22.17013|-78.82082|0
Vila|Ciego de Ávila|21.82643|-78.69361|0
Villa|Ciego de Ávila|21.99799|-78.63735|0
Villa María|Ciego de Ávila|22.0175|-78.66778|0
Villa Nueva|Ciego de Ávila|22.0|-78.65|0
Virginia|Ciego de Ávila|21.96799|-78.79904|0
Virginia|Ciego de Ávila|21.93528|-78.86833|0
Viscusia|Ciego de Ávila|22.24055|-78.97811|0
Vista Alegre|Ciego de Ávila|22.14389|-78.73194|0
Vista Alegre|Ciego de Ávila|21.98556|-78.82056|0
Vista Alegre|Ciego de Ávila|21.84861|-78.9175|0
Vistahermosa|Ciego de Ávila|21.97528|-78.82056|0
Warren|Ciego de Ávila|21.73333|-78.71667|0
Yumuri|Ciego de Ávila|21.84637|-78.68426|0
Yumurí|Ciego de Ávila|21.75417|-78.75611|0
Zaragoza|Ciego de Ávila|21.86193|-78.80729|0
Zarzal|Ciego de Ávila|22.24475|-78.57687|0
Zona María|Ciego de Ávila|22.25406|-78.85245|0
Zona del Central Stewart|Ciego de Ávila|21.74019|-78.79417|0
Abra de Castellón|Cienfuegos|22.2134|-80.1458|0
Abreus|Cienfuegos|22.27776|-80.5689|16711
Adrián Martínez|Cienfuegos|22.4|-80.58333|0
Aguacate|Cienfuegos|21.91815|-80.0758|0
Aguada de Pasajeros|Cienfuegos|22.3852|-80.84792|23606
Aguas Dulces|Cienfuegos|22.31667|-80.83333|0
Aguela|Cienfuegos|22.40733|-80.75929|0
Ahoga Gallinas|Cienfuegos|22.27725|-80.77906|0
Ajuria|Cienfuegos|22.48187|-80.29577|0
Alejandrina Lamas|Cienfuegos|22.41667|-80.8|0
Alemania|Cienfuegos|22.13333|-80.61667|0
Algodones|Cienfuegos|22.2425|-80.62778|0
Almendrina|Cienfuegos|22.16833|-80.67778|0
Almiquí|Cienfuegos|22.28333|-80.85|0
Altamira|Cienfuegos|22.28888|-80.40151|0
Amalia|Cienfuegos|22.37934|-80.37569|0
Ambuila|Cienfuegos|21.96661|-80.32303|0
Anaya|Cienfuegos|22.36274|-80.50213|0
Ancón|Cienfuegos|22.15604|-80.80775|0
Angelina|Cienfuegos|22.18473|-80.70981|0
Antonio Maceo|Cienfuegos|22.21667|-80.73333|0
Antonio Ramos|Cienfuegos|22.28333|-80.85|0
Antón Recio|Cienfuegos|22.17729|-80.60554|0
Arango|Cienfuegos|22.38333|-80.66667|0
Arboleda|Cienfuegos|22.25|-80.35|0
Arimao|Cienfuegos|22.07433|-80.31167|0
Ariza|Cienfuegos|22.27473|-80.4812|0
Armando Mestre|Cienfuegos|22.08841|-80.55083|0
Arrieta|Cienfuegos|22.33886|-80.41463|0
Arriete-Ciego Montero|Cienfuegos|22.34135|-80.40692|0
Arroyo Arenas|Cienfuegos|22.39815|-80.73417|0
Arroyo Colorado|Cienfuegos|22.25|-80.15|0
Arroyo Corrales|Cienfuegos|22.44562|-80.72593|0
Arroyo del Medio|Cienfuegos|21.98611|-80.29806|0
Asiento de Venero|Cienfuegos|22.42633|-80.71844|0
Asturia|Cienfuegos|22.33741|-80.73023|0
Asunción|Cienfuegos|22.31667|-80.81667|0
Añana|Cienfuegos|22.35|-80.76667|0
Babiney|Cienfuegos|22.31667|-80.53333|0
Babiney|Cienfuegos|22.17314|-80.80516|0
Balbín|Cienfuegos|22.4|-80.55|0
Balencita|Cienfuegos|22.41388|-80.53365|0
Barajagua|Cienfuegos|22.16337|-80.11798|0
Barrio Nuevo|Cienfuegos|22.43333|-80.71667|0
Batalla|Cienfuegos|22.21667|-80.78333|0
Batey Nuevo|Cienfuegos|22.41744|-80.60285|0
Batey Nuevo|Cienfuegos|22.35353|-80.31792|0
Baños Portadas|Cienfuegos|22.35108|-80.41194|0
Baños de Agua|Cienfuegos|22.35|-80.41667|0
Bebedero|Cienfuegos|22.21667|-80.16667|0
Belmonte|Cienfuegos|22.12155|-80.36338|0
Blanquizal|Cienfuegos|22.21339|-80.36897|0
Breñas|Cienfuegos|22.1706|-80.23855|0
Briones|Cienfuegos|22.3|-80.8|0
Buena Vista|Cienfuegos|22.2888|-80.59619|0
Buena Vista|Cienfuegos|22.18333|-80.35|0
Buenos Aires|Cienfuegos|21.96667|-80.15|0
Bécquer|Cienfuegos|22.28556|-80.45719|0
Cabada|Cienfuegos|22.21667|-80.18333|0
Cabagán|Cienfuegos|21.82531|-80.11452|0
Cafetal|Cienfuegos|22.44037|-80.74421|0
Cafetal|Cienfuegos|21.99615|-80.25353|0
Caimanera|Cienfuegos|22.16667|-80.55|0
Caimito|Cienfuegos|22.46667|-80.81667|0
Calera|Cienfuegos|22.18333|-80.46667|0
Caleta Muñoz|Cienfuegos|21.84765|-80.18227|0
California|Cienfuegos|22.48141|-80.37936|0
Callejas|Cienfuegos|22.2646|-80.15749|0
Callejas|Cienfuegos|22.24865|-80.16446|0
Camilo Cienfuegos|Cienfuegos|21.88006|-80.2341|0
Campo de Aterrizaje|Cienfuegos|22.31667|-80.28333|0
Cancelo|Cienfuegos|22.35|-80.9|0
Candelaria|Cienfuegos|22.33333|-80.38333|0
Candelaria|Cienfuegos|22.1966|-80.63536|0
Candelaria|Cienfuegos|22.18486|-80.4359|0
Canta Rana|Cienfuegos|22.18124|-80.4341|0
Canta Rana|Cienfuegos|22.43699|-80.46506|0
Cantabria|Cienfuegos|22.18392|-80.26837|0
Caracas|Cienfuegos|22.37968|-80.27732|0
Caracas|Cienfuegos|22.3775|-80.28004|0
Caracas|Cienfuegos|22.4|-80.31667|0
Carballosa|Cienfuegos|22.2228|-80.25932|0
Caridad|Cienfuegos|22.41667|-80.33333|0
Carilla|Cienfuegos|22.4|-80.7|0
Carmelina|Cienfuegos|22.16652|-80.7518|0
Carolina|Cienfuegos|22.21308|-80.5156|0
Carreño|Cienfuegos|22.35|-80.8|0
Cartagena|Cienfuegos|22.42447|-80.45873|0
Casa Grande|Cienfuegos|22.17722|-80.62778|0
Caserío|Cienfuegos|22.30895|-80.8052|0
Casimba|Cienfuegos|22.28813|-80.83382|0
Casino de la Playa|Cienfuegos|22.27174|-80.35898|0
Castellanos|Cienfuegos|22.3|-80.55|0
Castillito|Cienfuegos|22.28333|-80.7|0
Castillo de Jagua|Cienfuegos|22.06629|-80.4667|0
Catorce de Julio|Cienfuegos|22.24642|-80.53132|0
Caunao|Cienfuegos|22.17164|-80.39774|0
Cayama|Cienfuegos|22.25|-80.8|0
Cayamas|Cienfuegos|22.23333|-80.8|0
Cayo Carenas|Cienfuegos|22.08774|-80.45953|0
Cayo Dagame|Cienfuegos|22.3|-80.86667|0
Cayo Palma|Cienfuegos|22.3934|-80.60167|0
Caña Brava|Cienfuegos|22.159|-80.27044|0
Ceiba Hueca|Cienfuegos|22.37135|-80.35674|0
Centro Cubano|Cienfuegos|21.95532|-80.10866|0
Centro del Hato Matún|Cienfuegos|22.17056|-80.70278|0
Chaparra|Cienfuegos|22.10639|-80.54866|0
Charcas|Cienfuegos|22.16718|-80.63883|0
Charco Azul|Cienfuegos|21.96451|-80.06762|0
Charco Azul Arriba|Cienfuegos|22.00273|-80.06926|0
Charcones|Cienfuegos|22.4|-80.65|0
Chicharrones|Cienfuegos|22.30672|-80.19753|0
Chiquita|Cienfuegos|22.33333|-80.3|0
Chirigota|Cienfuegos|22.51667|-80.43333|0
Ciego Alonso|Cienfuegos|22.23723|-80.36564|0
Cien Rosas|Cienfuegos|21.98247|-80.06605|0
Cieneguita|Cienfuegos|22.27206|-80.611|0
Cienfuegos|Cienfuegos|22.14681|-80.4481|186644
Cienfueguera|Cienfuegos|22.3|-80.68333|0
Ciguatey|Cienfuegos|22.20083|-80.67528|0
Cimarrones|Cienfuegos|22.01869|-80.08469|0
Cinco de Septiembre|Cienfuegos|22.42744|-80.52217|0
Cirilo Figueredo|Cienfuegos|22.23333|-80.35|0
Cobre|Cienfuegos|22.2|-80.08333|0
Cocodrilo|Cienfuegos|22.32554|-80.88564|0
Codicia|Cienfuegos|22.14451|-80.24617|0
Colonia Adelaida|Cienfuegos|22.33333|-80.33333|0
Columbia|Cienfuegos|22.36875|-80.48566|0
Congojas|Cienfuegos|22.35151|-80.51105|0
Constancia|Cienfuegos|22.24261|-80.5815|0
Convento|Cienfuegos|22.28333|-80.86667|0
Corralillo|Cienfuegos|22.12209|-80.2723|0
Covadonga|Cienfuegos|22.28459|-80.48716|0
Covadonga|Cienfuegos|22.26906|-80.87143|0
Crespo|Cienfuegos|22.2097|-80.18388|0
Cristalina|Cienfuegos|22.33911|-80.48741|0
Cristalina|Cienfuegos|22.34007|-80.48907|0
Crucecitas|Cienfuegos|22.04792|-80.1702|0
Cruces|Cienfuegos|22.34282|-80.27082|24906
Cuatro Caminos|Cienfuegos|22.28333|-80.88333|0
Cuatro Caminos|Cienfuegos|22.16667|-80.45|0
Cuatro Caminos|Cienfuegos|21.96667|-80.11667|0
Cuatro Vientos|Cienfuegos|21.95221|-80.07682|0
Cuba Libre|Cienfuegos|22.20814|-80.42049|0
Cumanayagua|Cienfuegos|22.15247|-80.20354|38687
Dagame|Cienfuegos|22.26858|-80.33296|0
Delgado|Cienfuegos|22.4|-80.81667|0
Distrito Chicharrones|Cienfuegos|22.30325|-80.19478|0
Dolores|Cienfuegos|22.13333|-80.31667|0
Dolores|Cienfuegos|22.48333|-80.4|0
Dolores|Cienfuegos|22.16109|-80.29048|0
Dolores García|Cienfuegos|22.23333|-80.25|0
Domingo Alfonso|Cienfuegos|22.21667|-80.4|0
Dos Bocas|Cienfuegos|22.18278|-80.58583|0
Dos Bocas|Cienfuegos|22.47967|-80.83438|0
Dos Hermanas|Cienfuegos|22.21667|-80.46667|0
Dos Hermanas|Cienfuegos|22.39532|-80.90393|0
Dos Hermanos|Cienfuegos|22.36667|-80.26667|0
Dos Hermanos|Cienfuegos|22.26667|-80.81667|0
Dos Hermanos|Cienfuegos|22.26683|-80.54001|0
Dos de Mayo|Cienfuegos|22.25814|-80.87346|0
El Aguacate|Cienfuegos|22.33333|-80.78333|0
El Bajío|Cienfuegos|22.44615|-80.3661|0
El Berrinche|Cienfuegos|22.29341|-80.1713|0
El Bostezo|Cienfuegos|22.34368|-80.30088|0
El Carmen|Cienfuegos|22.26667|-80.88333|0
El Chapeo|Cienfuegos|22.3|-80.86667|0
El Colorado|Cienfuegos|21.87604|-80.1505|0
El Copey|Cienfuegos|22.4|-80.3|0
El Corojo|Cienfuegos|22.4473|-80.62453|0
El Corojo|Cienfuegos|22.44658|-80.43351|0
El Corojo|Cienfuegos|22.46881|-80.44867|0
El Delirio|Cienfuegos|22.43333|-80.25|0
El Desengaño|Cienfuegos|22.41667|-80.45|0
El Desvío|Cienfuegos|22.17048|-80.37394|0
El Diamante|Cienfuegos|22.45|-80.6|0
El Diamante|Cienfuegos|22.24178|-80.84645|0
El Español|Cienfuegos|22.43333|-80.36667|0
El Granizo|Cienfuegos|22.18781|-80.2|0
El Guabairo|Cienfuegos|22.17757|-80.29462|0
El Güiro|Cienfuegos|22.03523|-80.38709|0
El Jovero|Cienfuegos|22.1177|-80.17069|0
El Junco|Cienfuegos|22.12707|-80.38897|0
El Junco|Cienfuegos|22.0248|-80.25143|0
El Junco|Cienfuegos|22.14297|-80.65627|0
El Junco|Cienfuegos|22.12663|-80.3849|0
El Junco|Cienfuegos|22.35761|-80.39879|0
El Jíbaro|Cienfuegos|22.18081|-80.10828|0
El Jíbaro|Cienfuegos|22.17885|-80.10843|0
El Mamey|Cienfuegos|22.05665|-80.14237|0
El Mango|Cienfuegos|22.38824|-80.3456|0
El Mango|Cienfuegos|22.19489|-80.24365|0
El Mango|Cienfuegos|22.19515|-80.24331|0
El Mango|Cienfuegos|22.36028|-80.50245|0
El Manguito|Cienfuegos|22.36667|-80.58333|0
El Manguito|Cienfuegos|22.19615|-80.2352|0
El Marino|Cienfuegos|22.1928|-80.15721|0
El Naranjal|Cienfuegos|21.97322|-80.21716|0
El Naranjito|Cienfuegos|22.22296|-80.2073|0
El Naranjo|Cienfuegos|22.16068|-80.6554|0
El Naranjo|Cienfuegos|22.37095|-80.34279|0
El Naranjo|Cienfuegos|21.92077|-80.12912|0
El Negrito|Cienfuegos|22.04856|-80.28712|0
El Nicho|Cienfuegos|22.03224|-80.12068|0
El No|Cienfuegos|22.28972|-80.16528|0
El Número Uno|Cienfuegos|22.3|-80.76667|0
El Palmar|Cienfuegos|22.4|-80.35|0
El Pelayo|Cienfuegos|22.35|-80.36667|0
El Peñasco|Cienfuegos|22.24451|-80.11735|0
El Peñasco|Cienfuegos|22.24313|-80.12603|0
El Pino|Cienfuegos|22.36667|-80.25|0
El Pino|Cienfuegos|22.48009|-80.25346|0
El Pino|Cienfuegos|22.33298|-80.53614|0
El Piojo|Cienfuegos|22.19259|-80.47298|0
El Plátano|Cienfuegos|22.55|-80.45|0
El Porvenir|Cienfuegos|22.34458|-80.43723|0
El Retiro|Cienfuegos|22.01667|-80.3|0
El Roble|Cienfuegos|22.03278|-80.34767|0
El Rosario|Cienfuegos|22.42027|-80.4768|0
El Salado|Cienfuegos|22.5116|-80.40454|0
El Salado|Cienfuegos|22.51083|-80.40472|0
El Salado|Cienfuegos|22.21255|-80.46365|0
El Salobre|Cienfuegos|22.18417|-80.62028|0
El Salto|Cienfuegos|22.41095|-80.34504|0
El Silencio|Cienfuegos|22.39505|-80.34665|0
El Sopapo|Cienfuegos|21.95899|-80.16131|0
El Tabloncito|Cienfuegos|22.16139|-80.19021|0
El Tablón|Cienfuegos|22.14818|-80.12801|0
El Tejón|Cienfuegos|22.23559|-80.17861|0
El Túnel|Cienfuegos|22.10321|-80.12468|0
El Uno|Cienfuegos|22.42272|-80.82201|0
Elena Rodríguez|Cienfuegos|22.23333|-80.33333|0
Elpidio Gómez|Cienfuegos|22.2765|-80.42238|0
Elpidio Gómez|Cienfuegos|22.20057|-80.41938|0
Encarnación|Cienfuegos|22.19983|-80.60274|0
Encrucijada|Cienfuegos|22.11667|-80.55|0
Enlace Capitán|Cienfuegos|22.38333|-80.66667|0
Enriqueta|Cienfuegos|22.33333|-80.4|0
Entronque Abreus|Cienfuegos|22.30106|-80.6322|0
Entronque Minas|Cienfuegos|22.13426|-80.17447|0
Entronque de Rosita|Cienfuegos|22.3054|-80.74906|0
Entronque la Tatagua|Cienfuegos|21.89164|-80.23998|0
Esles de Venero|Cienfuegos|22.4101|-80.73028|0
Espartaco|Cienfuegos|22.28022|-80.34896|0
Esperanza|Cienfuegos|22.3|-80.56667|0
Esperanza|Cienfuegos|22.30057|-80.22691|0
Esperanza|Cienfuegos|22.21667|-80.25|0
Esperanza|Cienfuegos|22.15|-80.66667|0
Esperanza|Cienfuegos|22.29525|-80.32463|0
Espinal|Cienfuegos|22.19833|-80.7|0
Figueredo|Cienfuegos|22.21667|-80.33333|0
Floresta|Cienfuegos|22.21688|-80.27623|0
Fortuna|Cienfuegos|22.38333|-80.88333|0
Fortín|Cienfuegos|22.18944|-80.60722|0
Franco|Cienfuegos|22.31667|-80.68333|0
Fructuoso Rodríguez|Cienfuegos|22.2222|-80.4494|0
Galeón|Cienfuegos|22.36734|-80.90192|0
Galindo|Cienfuegos|22.22054|-80.68294|0
García|Cienfuegos|22.21667|-80.46667|0
Gardo|Cienfuegos|22.06547|-80.29177|0
Gavilan|Cienfuegos|21.97751|-80.32379|0
Gaviña|Cienfuegos|21.96657|-80.16843|0
Guabairo|Cienfuegos|22.161|-80.30628|0
Guabinas|Cienfuegos|22.18922|-80.60479|0
Guachinanga|Cienfuegos|22.1285|-80.10698|0
Guachinango|Cienfuegos|22.33333|-80.3|0
Guajimico|Cienfuegos|21.9311|-80.30039|0
Guanajal|Cienfuegos|22.1725|-80.62|0
Guanal|Cienfuegos|22.45|-80.43333|0
Guanal|Cienfuegos|22.41701|-80.31569|0
Guanal Grande|Cienfuegos|22.22576|-80.82432|0
Guanaroca|Cienfuegos|22.06861|-80.40043|0
Guanayara|Cienfuegos|21.9505|-80.04334|0
Guanero|Cienfuegos|22.41667|-80.8|0
Guanito|Cienfuegos|22.30908|-80.80481|0
Guaos|Cienfuegos|22.14101|-80.30795|0
Guasimal|Cienfuegos|22.16408|-80.67787|0
Guayabales|Cienfuegos|22.28474|-80.74059|0
Guayabito|Cienfuegos|22.44737|-80.55034|0
Gutiérrez|Cienfuegos|22.47705|-80.54204|0
Guásimas|Cienfuegos|22.43333|-80.33333|0
Guásimas|Cienfuegos|22.35|-80.85|0
Hacienda Yaguaramas|Cienfuegos|22.26667|-80.78333|0
Hondones|Cienfuegos|22.14327|-80.61469|0
Hormiguero|Cienfuegos|22.23333|-80.33333|0
Horquita|Cienfuegos|22.20369|-80.77255|0
Horquitas|Cienfuegos|22.2021|-80.77189|0
Hortensia|Cienfuegos|22.31667|-80.36667|0
Hoyo de Padilla|Cienfuegos|22.03945|-80.22636|0
Indio|Cienfuegos|22.45|-80.75|0
Indio|Cienfuegos|22.4|-80.78333|0
Jabacoa|Cienfuegos|22.37725|-80.60541|0
Jagüey Chico|Cienfuegos|22.4266|-80.89391|0
Jibarú|Cienfuegos|22.31667|-80.6|0
Jicones|Cienfuegos|22.45946|-80.85502|0
Jicotea|Cienfuegos|22.22233|-80.329|0
Jiménez|Cienfuegos|22.43333|-80.53333|0
Jiquí|Cienfuegos|22.29444|-80.76667|0
Jobo Salto|Cienfuegos|22.28333|-80.75|0
Jocuma|Cienfuegos|22.25743|-80.8857|0
Jorrín|Cienfuegos|22.4|-80.83333|0
Josefa|Cienfuegos|22.46667|-80.51667|0
José Chávez|Cienfuegos|22.28333|-80.36667|0
José Fonseca|Cienfuegos|22.23333|-80.38333|0
José María Cartaya|Cienfuegos|22.33333|-80.53333|0
José María Rodríguez|Cienfuegos|22.31667|-80.51667|0
Jova|Cienfuegos|22.33199|-80.21623|0
Juan García|Cienfuegos|22.35|-80.61667|0
Juana Ramírez|Cienfuegos|22.43333|-80.46667|0
Juanón|Cienfuegos|22.32758|-80.26901|0
Julián|Cienfuegos|22.33333|-80.45|0
Junco Nuevo|Cienfuegos|22.12952|-80.402|0
Juraguá|Cienfuegos|22.09783|-80.55666|0
Jurisdicción|Cienfuegos|22.24192|-80.27375|0
Júcaro|Cienfuegos|22.17444|-80.65|0
La Azotea|Cienfuegos|22.06667|-80.3|0
La Baría|Cienfuegos|22.3347|-80.39288|0
La Bomba|Cienfuegos|22.01066|-80.38012|0
La Bomba Vieja|Cienfuegos|21.99603|-80.37572|0
La Boruga|Cienfuegos|22.36193|-80.37745|0
La Caldera|Cienfuegos|22.11667|-80.31667|0
La Caleta|Cienfuegos|22.28046|-80.15467|0
La Caleta|Cienfuegos|22.28033|-80.15475|0
La Campana|Cienfuegos|22.07948|-80.3835|0
La Caoba|Cienfuegos|22.31154|-80.84987|0
La Caridad|Cienfuegos|22.40874|-80.22838|0
La Caridad|Cienfuegos|22.28333|-80.51667|0
La Caridad|Cienfuegos|22.19142|-80.37641|0
La Caridad|Cienfuegos|22.15578|-80.62087|0
La Caridad|Cienfuegos|22.43856|-80.88231|0
La Caridad|Cienfuegos|22.19146|-80.37633|0
La Carrera|Cienfuegos|22.3249|-80.76708|0
La Ceiba|Cienfuegos|22.3|-80.63333|0
La Ceiba|Cienfuegos|22.28333|-80.6|0
La Ceiba|Cienfuegos|22.22479|-80.77034|0
La Cidra|Cienfuegos|22.1341|-80.15516|0
La Cidra|Cienfuegos|22.13516|-80.15502|0
La Ciruela|Cienfuegos|22.46824|-80.44607|0
La Cruz|Cienfuegos|22.15|-80.61667|0
La Emilia|Cienfuegos|22.46719|-80.53903|0
La Entrada|Cienfuegos|22.52999|-80.45475|0
La Esperanza|Cienfuegos|22.35|-80.35|0
La Esperanza|Cienfuegos|22.33333|-80.86667|0
La Estanislaa|Cienfuegos|22.4|-80.51667|0
La Estrella|Cienfuegos|22.46362|-80.39198|0
La Estrella|Cienfuegos|22.4321|-80.61808|0
La Gallina|Cienfuegos|22.41667|-80.75|0
La Gansa|Cienfuegos|22.3|-80.73333|0
La Granjita|Cienfuegos|22.38119|-80.60048|0
La Güira|Cienfuegos|22.43333|-80.51667|0
La Josefa|Cienfuegos|22.15571|-80.38385|0
La Juanita|Cienfuegos|22.21616|-80.41382|0
La Juanita|Cienfuegos|22.38585|-80.42808|0
La Julia|Cienfuegos|22.26667|-80.86667|0
La Jutía|Cienfuegos|21.9325|-80.29833|0
La Jutía|Cienfuegos|22.21471|-80.11784|0
La Jíquima|Cienfuegos|22.33333|-80.75|0
La Jíquima|Cienfuegos|22.18983|-80.10868|0
La Larguita|Cienfuegos|22.35818|-80.6383|0
La Legua|Cienfuegos|22.463|-80.29337|0
La Legua|Cienfuegos|22.02503|-80.31276|0
La Leonor|Cienfuegos|22.38162|-80.5163|0
La Lima|Cienfuegos|22.38333|-80.31667|0
La Lolita|Cienfuegos|22.37245|-80.49281|0
La Loma|Cienfuegos|22.52464|-80.42701|0
La Loma|Cienfuegos|22.08061|-80.54568|0
La Lometa|Cienfuegos|22.56727|-80.25305|0
La Luisa|Cienfuegos|22.41667|-80.56667|0
La Luisa|Cienfuegos|22.19558|-80.45102|0
La Luisa Uno|Cienfuegos|22.19152|-80.44897|0
La Luz|Cienfuegos|22.06667|-80.51667|0
La Macana|Cienfuegos|22.26043|-80.37231|0
La Majagua|Cienfuegos|22.31667|-80.83333|0
La Maltina|Cienfuegos|22.323|-80.15543|0
La Manchuria|Cienfuegos|22.28898|-80.33964|0
La Margarita|Cienfuegos|22.35|-80.43333|0
La Margarita|Cienfuegos|22.20234|-80.36056|0
La Margarita|Cienfuegos|22.23161|-80.47315|0
La Matilde|Cienfuegos|22.41667|-80.46667|0
La Mercedes|Cienfuegos|22.31667|-80.88333|0
La Milpa|Cienfuegos|22.07177|-80.45473|0
La Modelo|Cienfuegos|22.40728|-80.40327|0
La Palma|Cienfuegos|22.45|-80.75|0
La Palma|Cienfuegos|22.29477|-80.17852|0
La Parra|Cienfuegos|22.20743|-80.16501|0
La Paula|Cienfuegos|22.42481|-80.76708|0
La Paz|Cienfuegos|22.5|-80.38333|0
La Pedrera|Cienfuegos|22.31927|-80.29487|0
La Peseta|Cienfuegos|22.26866|-80.39821|0
La Piedra|Cienfuegos|22.23942|-80.14159|0
La Pimienta|Cienfuegos|22.17633|-80.61897|0
La Piragua|Cienfuegos|22.44251|-80.36881|0
La Pollera|Cienfuegos|22.26493|-80.71589|0
La Puntilla|Cienfuegos|22.1539|-80.75567|0
La Quinta|Cienfuegos|22.4|-80.3|0
La Ramona|Cienfuegos|22.35|-80.35|0
La Ramona|Cienfuegos|22.06667|-80.48333|0
La Ramona|Cienfuegos|22.44033|-80.70542|0
La Redonda|Cienfuegos|22.29169|-80.66875|0
La Represa|Cienfuegos|22.37694|-80.76553|0
La Reunión|Cienfuegos|22.43333|-80.6|0
La Rosa|Cienfuegos|22.175|-80.63861|0
La Sierrita|Cienfuegos|21.9939|-80.28375|0
La Sortija|Cienfuegos|22.4|-80.61667|0
La Teresa|Cienfuegos|22.28163|-80.20957|0
La Terminal|Cienfuegos|22.1|-80.15|0
La Tinajita|Cienfuegos|22.0089|-80.2932|0
La Tosa|Cienfuegos|22.23333|-80.36667|0
La Tres|Cienfuegos|22.43619|-80.81142|0
La Trinidad|Cienfuegos|22.33333|-80.55|0
La Turbina|Cienfuegos|22.23056|-80.57704|0
La Turbina|Cienfuegos|22.34629|-80.31818|0
La Unión|Cienfuegos|22.3|-80.48333|0
La Unión|Cienfuegos|22.3|-80.43333|0
La Vega|Cienfuegos|22.4161|-80.32339|0
La Vega|Cienfuegos|22.37267|-80.56878|0
La Victoria|Cienfuegos|22.45674|-80.54379|0
La Yaba|Cienfuegos|22.38333|-80.65|0
La Yaba|Cienfuegos|21.90005|-80.22733|0
La Yagua|Cienfuegos|22.46667|-80.78333|0
La Yuca|Cienfuegos|22.15593|-80.59165|0
La Yuguera|Cienfuegos|22.28476|-80.48712|0
Laberinto|Cienfuegos|22.27279|-80.5901|0
Laberinto|Cienfuegos|22.41667|-80.76667|0
Laguna de Ojo de Agua|Cienfuegos|22.0725|-80.56139|0
Lagunas Los Hoyos|Cienfuegos|22.21472|-80.62861|0
Lagunillas|Cienfuegos|22.1608|-80.36401|0
Lagunitas|Cienfuegos|22.49326|-80.51409|0
Lajas|Cienfuegos|22.41436|-80.29363|22602
Lajitas|Cienfuegos|22.26814|-80.29791|0
Lajitas|Cienfuegos|22.5177|-80.44545|0
Laos|Cienfuegos|22.30538|-80.47831|0
Larga|Cienfuegos|22.36667|-80.36667|0
Las Auras|Cienfuegos|22.04898|-80.39866|0
Las Cajas|Cienfuegos|22.45415|-80.77788|0
Las Cañas|Cienfuegos|22.4|-80.75|0
Las Cañas|Cienfuegos|21.93769|-80.22188|0
Las Charcas|Cienfuegos|22.4|-80.46667|0
Las Glorias|Cienfuegos|22.4|-80.5|0
Las Glorias|Cienfuegos|22.38333|-80.5|0
Las Lometas|Cienfuegos|22.57358|-80.2997|0
Las Medidas|Cienfuegos|22.39896|-80.57108|0
Las Medidas|Cienfuegos|22.4312|-80.58069|0
Las Mercedes|Cienfuegos|22.30833|-80.86667|0
Las Moscas|Cienfuegos|22.07271|-80.26506|0
Las Nuevas|Cienfuegos|22.4337|-80.25482|0
Las Playas|Cienfuegos|22.0098|-80.14869|0
Las Pozas|Cienfuegos|22.28333|-80.23333|0""",
        """Las Quinientas|Cienfuegos|22.12078|-80.53523|0
Las Vegas|Cienfuegos|21.98786|-80.19496|0
Las Vegas|Cienfuegos|22.2667|-80.2333|0
Las Yaguas|Cienfuegos|22.45877|-80.75991|0
Las Yeguas|Cienfuegos|22.36667|-80.76667|0
Lavadero|Cienfuegos|22.31667|-80.73333|0
Lequeito|Cienfuegos|22.46149|-80.49509|0
Limones|Cienfuegos|22.28802|-80.50511|0
Limpio de Río|Cienfuegos|22.34996|-80.34832|0
Loma Abreus|Cienfuegos|22.16112|-80.35473|0
Loma de Marsillán|Cienfuegos|22.28444|-80.30069|0
Lomas Grandes|Cienfuegos|22.22235|-80.17745|0
Lomitas|Cienfuegos|22.23989|-80.17116|0
Los Bayates|Cienfuegos|22.45|-80.26667|0
Los Burros|Cienfuegos|22.46796|-80.83707|0
Los Cedros|Cienfuegos|22.43333|-80.58333|0
Los Cedros|Cienfuegos|22.38333|-80.26667|0
Los Cedros|Cienfuegos|22.11565|-80.24452|0
Los Cocos|Cienfuegos|22.16833|-80.58222|0
Los Corrales|Cienfuegos|22.25|-80.61667|0
Los Cubereteros|Cienfuegos|22.31667|-80.55|0
Los Fuentes|Cienfuegos|22.4167|-80.30702|0
Los Guaos|Cienfuegos|22.41363|-80.33397|0
Los Hoyos|Cienfuegos|22.38333|-80.56667|0
Los Mangos|Cienfuegos|22.26667|-80.85|0
Los Pinos|Cienfuegos|22.28002|-80.61281|0
Los Quemados|Cienfuegos|22.24246|-80.6275|0
Los Ángeles|Cienfuegos|22.28333|-80.86667|0
Macagua|Cienfuegos|22.51667|-80.41667|0
Macagua|Cienfuegos|22.26667|-80.71667|0
Magdalena|Cienfuegos|22.27445|-80.80296|0
Mal Tiempo|Cienfuegos|22.31777|-80.2669|0
Mal Tiempo Kilómetro Cinco|Cienfuegos|22.31792|-80.23178|0
Mala Fama|Cienfuegos|22.56667|-80.41667|0
Malezas|Cienfuegos|22.27078|-80.26908|0
Malezas|Cienfuegos|22.52747|-80.47291|0
Mameyes|Cienfuegos|22.3|-80.76667|0
Mamoncillo|Cienfuegos|22.35|-80.4|0
Mana|Cienfuegos|22.16667|-80.63333|0
Manacas|Cienfuegos|22.43149|-80.38281|0
Manacas|Cienfuegos|22.19168|-80.45785|0
Manaquitas|Cienfuegos|22.24031|-80.25072|0
Mandinga|Cienfuegos|22.18861|-80.175|0
Manzano|Cienfuegos|22.43845|-80.29192|0
Maraboto|Cienfuegos|22.31691|-80.36556|0
Margarita|Cienfuegos|22.4|-80.45|0
Margarita|Cienfuegos|22.3|-80.8|0
Mariposa|Cienfuegos|22.4|-80.81667|0
Marsillán|Cienfuegos|22.29806|-80.30567|0
Marsillán Escuela|Cienfuegos|22.29148|-80.30352|0
Marta Abreu|Cienfuegos|22.36167|-80.24554|0
Mascota|Cienfuegos|22.37038|-80.76972|0
Mata la Niña|Cienfuegos|22.35|-80.58333|0
Matún|Cienfuegos|22.17444|-80.71333|0
Mayarí|Cienfuegos|21.9651|-80.13713|0
Mercedes|Cienfuegos|22.24389|-80.78702|0
Mieles|Cienfuegos|22.19986|-80.2534|0
Mijalito|Cienfuegos|22.15928|-80.72217|0
Minas Uno|Cienfuegos|21.94591|-80.16149|0
Monforte|Cienfuegos|21.97194|-80.27836|0
Mono Prieto|Cienfuegos|22.33736|-80.72756|0
Monte Bonito|Cienfuegos|22.38333|-80.53333|0
Monte Tres|Cienfuegos|22.38955|-80.77144|0
Mora|Cienfuegos|22.37518|-80.29103|0
Morales|Cienfuegos|22.38333|-80.9|0
Moreira|Cienfuegos|22.22222|-80.62167|0
Muela Quieta|Cienfuegos|22.41667|-80.66667|0
Mártires de Barbados|Cienfuegos|22.05193|-80.41519|0
Mártires de Bolivia|Cienfuegos|22.12605|-80.56036|0
Mártires de Cumanayagua|Cienfuegos|22.16809|-80.21088|0
Naranjito|Cienfuegos|22.02724|-80.09195|0
Natalia|Cienfuegos|22.26667|-80.78333|0
Natalia|Cienfuegos|22.11667|-80.58333|0
Navarro|Cienfuegos|22.10333|-80.12389|0
Nuestra Señora de Belén|Cienfuegos|22.38333|-80.76667|0
Nueva Industria|Cienfuegos|22.38555|-80.91054|0
Nuevo Arimao|Cienfuegos|22.06531|-80.30244|0
Nuevo Laberinto|Cienfuegos|22.25809|-80.59157|0
Ojo de Agua|Cienfuegos|22.36667|-80.53333|0
Ojo de Agua|Cienfuegos|22.31667|-80.61667|0
Ojo de Agua|Cienfuegos|22.20895|-80.26391|0
Ojo de Agua|Cienfuegos|22.2935|-80.7065|0
Ojo del Agua|Cienfuegos|22.15223|-80.71178|0
Oquendo|Cienfuegos|22.40625|-80.80121|0
Orozco|Cienfuegos|22.23333|-80.81667|0
Ortega|Cienfuegos|22.28333|-80.85|0
Osvaldo Fuentes|Cienfuegos|22.26389|-80.1575|0
O’Bourke|Cienfuegos|22.16419|-80.4632|0
Paisito|Cienfuegos|22.1829|-80.38382|0
Palma|Cienfuegos|22.43333|-80.3|0
Palma Escuadra Ateje|Cienfuegos|22.33333|-80.35|0
Palma Larga|Cienfuegos|22.25591|-80.8533|0
Palma Rayo|Cienfuegos|22.43474|-80.56285|0
Palma Rayo|Cienfuegos|22.43653|-80.5588|0
Palma Sola|Cienfuegos|22.25585|-80.43783|0
Palma Sola|Cienfuegos|21.92575|-80.28685|0
Palmarejo|Cienfuegos|22.36667|-80.81667|0
Palmarito|Cienfuegos|22.31667|-80.7|0
Palmarito|Cienfuegos|22.28333|-80.88333|0
Palmarito|Cienfuegos|22.13991|-80.67171|0
Palmarito|Cienfuegos|22.2438|-80.24861|0
Palmarito|Cienfuegos|21.93676|-80.258|0
Palmarito de Marcelo|Cienfuegos|22.4|-80.3|0
Palmira|Cienfuegos|22.24217|-80.39164|23078
Pamplona|Cienfuegos|22.21667|-80.8|0
Paradero de Camarones|Cienfuegos|22.31127|-80.3139|0
Paraíso|Cienfuegos|22.53333|-80.41667|0
Parque Alto|Cienfuegos|22.36649|-80.50901|0
Parque Alto|Cienfuegos|22.36627|-80.50975|0
Parra|Cienfuegos|22.3|-80.83333|0
Pasacaballos|Cienfuegos|22.05898|-80.45613|0
Paso Lado|Cienfuegos|22.45368|-80.32399|0
Paso Tejar Viejo|Cienfuegos|22.38333|-80.51667|0
Paso del Medio|Cienfuegos|22.23949|-80.32326|0
Pastora|Cienfuegos|22.38333|-80.45|0
Pedroso|Cienfuegos|22.4|-80.85|0
Pepe Rivas|Cienfuegos|22.20186|-80.4252|0
Pepito Tey|Cienfuegos|22.12747|-80.33611|0
Peralejo Gordo|Cienfuegos|22.22308|-80.62097|0
Perche|Cienfuegos|22.06667|-80.45|0
Perseverancia|Cienfuegos|22.35795|-80.77319|0
Playa El Inglés|Cienfuegos|21.87316|-80.2436|0
Playa Yaguanabo|Cienfuegos|21.86182|-80.21156|0
Ponce|Cienfuegos|22.1425|-80.62389|0
Portielles|Cienfuegos|22.26872|-80.66596|0
Portilla|Cienfuegos|22.22735|-80.47151|0
Porvenir|Cienfuegos|22.20139|-80.74556|0
Porvenir|Cienfuegos|22.22691|-80.18875|0
Potrerillo|Cienfuegos|22.2678|-80.1441|0
Potrero Sotolongo|Cienfuegos|22.5|-80.3|0
Pozo Cercado|Cienfuegos|22.33937|-80.87339|0
Presidio|Cienfuegos|22.41667|-80.78333|0
Primera de Toranzo|Cienfuegos|22.15|-80.58333|0
Prosperidad|Cienfuegos|22.35|-80.35|0
Pueblo Mocho|Cienfuegos|22.02568|-80.3373|0
Pueblo Nuevo|Cienfuegos|22.33333|-80.78333|0
Pueblo Nuevo|Cienfuegos|22.1972|-80.37427|0
Puerto Príncipe|Cienfuegos|22.45|-80.71667|0
Punta Gorda|Cienfuegos|22.13083|-80.44389|0
Páez|Cienfuegos|22.26667|-80.21667|0
Quesada|Cienfuegos|22.0981|-80.34613|0
Quiñones|Cienfuegos|22.20913|-80.21408|0
Rafaelito|Cienfuegos|22.13997|-80.18837|0
Ramírez|Cienfuegos|22.21667|-80.36667|0
Ramón Balboa|Cienfuegos|22.35136|-80.3067|0
Rancho Luna|Cienfuegos|22.0397|-80.42669|0
Real Campiña|Cienfuegos|22.32592|-80.77924|0
Recompensa|Cienfuegos|22.33785|-80.70836|0
Recreo|Cienfuegos|22.16667|-80.24714|0
Recurso|Cienfuegos|22.24361|-80.42014|0
Recurso|Cienfuegos|22.24301|-80.41921|0
Recurso Uno|Cienfuegos|22.25371|-80.39726|0
Refugio|Cienfuegos|22.27597|-80.86196|0
Refugio|Cienfuegos|22.24984|-80.16264|0
Reparador|Cienfuegos|22.31667|-80.56667|0
Retaguardia|Cienfuegos|22.46667|-80.83333|0
Retiro|Cienfuegos|22.3|-80.83333|0
Rincón Malo|Cienfuegos|22.21667|-80.75|0
Rincón Mato|Cienfuegos|22.20778|-80.7475|0
Rincón de Las Mercedes|Cienfuegos|22.33092|-80.2|0
Rincón del Toro|Cienfuegos|22.15311|-80.68013|0
Rodas|Cienfuegos|22.34185|-80.5558|19212
Rosalba|Cienfuegos|22.21667|-80.11667|0
Rosario|Cienfuegos|22.15|-80.35|0
Rosario|Cienfuegos|22.28183|-80.89094|0
Rosita|Cienfuegos|22.30585|-80.75604|0
Río Chiquito|Cienfuegos|21.955|-80.24387|0
Río Hondo|Cienfuegos|21.83387|-80.15455|0
Sabana Bonita|Cienfuegos|22.35|-80.61667|0
Sabana Miguel|Cienfuegos|22.20099|-80.36861|0
Sabanazo|Cienfuegos|22.28817|-80.61332|0
Sabanita|Cienfuegos|21.97967|-80.18266|0
Salobre|Cienfuegos|22.36413|-80.4989|0
San Agustín|Cienfuegos|22.35|-80.31667|0
San Agustín|Cienfuegos|22.13333|-80.2|0
San Agustín de Ocuje|Cienfuegos|22.11667|-80.1|0
San Alejo|Cienfuegos|22.40129|-80.2848|0
San Antonio|Cienfuegos|22.40595|-80.43549|0
San Antón|Cienfuegos|22.10315|-80.33052|132
San Blas|Cienfuegos|21.98931|-80.2224|0
San Esteban|Cienfuegos|22.19621|-80.36826|0
San Felipe|Cienfuegos|22.28333|-80.58333|0
San Fernando de Camarones|Cienfuegos|22.24514|-80.29631|0
San Francisco|Cienfuegos|22.36667|-80.25|0
San Francisco|Cienfuegos|22.35|-80.25|0
San Ignacio|Cienfuegos|22.17856|-80.77628|0
San Ignacio|Cienfuegos|22.23988|-80.49807|0
San Isidro|Cienfuegos|22.39099|-80.26068|0
San Jacinto|Cienfuegos|22.4|-80.85|0
San Joaquín|Cienfuegos|22.4|-80.31667|0
San Joaquín|Cienfuegos|22.1875|-80.73361|0
San José|Cienfuegos|22.34672|-80.77864|0
San José|Cienfuegos|22.5|-80.26667|0
San José|Cienfuegos|21.95021|-80.26433|0
San Juan|Cienfuegos|21.92184|-80.27179|0
San Lino|Cienfuegos|22.39119|-80.54714|0
San Luis|Cienfuegos|22.49194|-80.43571|0
San Manuel|Cienfuegos|22.36667|-80.61667|0
San Marcos Nuevo|Cienfuegos|22.51189|-80.28638|0
San Mateo|Cienfuegos|22.10515|-80.37418|0
San Miguel|Cienfuegos|22.35|-80.86667|0
San Narciso|Cienfuegos|22.06558|-80.2141|0
San Nicolás|Cienfuegos|22.24508|-80.47375|0
San Nicolás de Palermo|Cienfuegos|22.15|-80.76667|0
San Nicolás de Vista Hermosa|Cienfuegos|22.2|-80.78333|0
San Pedro|Cienfuegos|22.43333|-80.81667|0
San Pedro|Cienfuegos|22.18025|-80.25951|0
San Rafael|Cienfuegos|22.43333|-80.26667|0
San Rafael|Cienfuegos|22.38333|-80.58333|0
San Rafael|Cienfuegos|22.29364|-80.89178|0
San Rafael|Cienfuegos|22.2164|-80.75296|0
San Ramón|Cienfuegos|22.36667|-80.33333|0
Santa Ana|Cienfuegos|22.36667|-80.35|0
Santa Cecilia|Cienfuegos|22.5|-80.3|0
Santa Clara|Cienfuegos|22.31667|-80.63333|0
Santa Elena|Cienfuegos|22.32996|-80.59503|0
Santa Elena|Cienfuegos|22.34087|-80.59607|0
Santa Fe|Cienfuegos|22.35235|-80.81352|0
Santa Felicia|Cienfuegos|22.41317|-80.86522|0
Santa Francisca|Cienfuegos|22.3|-80.8|0
Santa Inés|Cienfuegos|22.35|-80.35|0
Santa Inés|Cienfuegos|22.50071|-80.47793|0
Santa Isabel|Cienfuegos|22.20236|-80.29968|0
Santa Isabel|Cienfuegos|22.23174|-80.14077|0
Santa Lucía|Cienfuegos|22.21889|-80.57833|0
Santa Marta|Cienfuegos|22.30706|-80.6414|0
Santa Martina|Cienfuegos|22.04141|-80.35436|0
Santa María|Cienfuegos|22.45|-80.71667|0
Santa María|Cienfuegos|22.36667|-80.63333|0
Santa María|Cienfuegos|22.28333|-80.51667|0
Santa Rita|Cienfuegos|22.11598|-80.25553|0
Santa Rosa|Cienfuegos|22.40393|-80.38641|0
Santa Rosa|Cienfuegos|22.18896|-80.38129|0
Santa Rosalía|Cienfuegos|22.23278|-80.59361|0
Santa Susana|Cienfuegos|22.47944|-80.27426|0
Santa Teresa|Cienfuegos|22.35|-80.38333|0
Santa Teresa|Cienfuegos|22.31046|-80.85014|0
Santana|Cienfuegos|22.38008|-80.87649|0
Santiago de Cartagena|Cienfuegos|22.5072|-80.52044|0
Santo Tomás|Cienfuegos|22.45|-80.36667|0
Santo Tomás|Cienfuegos|22.26667|-80.31667|0
Santón|Cienfuegos|22.2|-80.35|0
Sardinas|Cienfuegos|22.28333|-80.23333|0
Segunda Palma|Cienfuegos|22.21667|-80.26667|0
Seibabo|Cienfuegos|22.10918|-80.22236|0
Silverita|Cienfuegos|22.2563|-80.5068|0
Simon Bolivar|Cienfuegos|22.3417|-79.2183|0
Simona|Cienfuegos|22.26667|-80.88333|0
Simpatía|Cienfuegos|22.21004|-80.56427|0
Socorro|Cienfuegos|22.4|-80.83333|0
Soledad|Cienfuegos|22.49136|-80.43773|0
Soledad|Cienfuegos|22.13176|-80.33946|0
Soria|Cienfuegos|22.31667|-80.78333|0
Sotero Nirson|Cienfuegos|22.33333|-80.68333|0
Soto|Cienfuegos|22.15|-80.36667|0
Sucesión de Cartaya|Cienfuegos|22.31667|-80.55|0
Sucesión de Cartaya|Cienfuegos|22.28333|-80.55|0
Sucursal de Rodríguez|Cienfuegos|22.23333|-80.33333|0
Sumidero|Cienfuegos|22.44723|-80.85665|0
Tales Diaz|Cienfuegos|22.30063|-80.26994|0
Tamarindo|Cienfuegos|22.05321|-80.3179|0
Tanteo|Cienfuegos|22.35|-80.53333|0
Tejar la Palma|Cienfuegos|22.13333|-80.41667|0
Teresa y Cometa|Cienfuegos|22.3|-80.43333|0
Tierra Nueva|Cienfuegos|22.31667|-80.7|0
Tierras Nuevas|Cienfuegos|22.28333|-80.16667|0
Toribio Lima|Cienfuegos|22.4992|-80.30496|0
Torre Quemada|Cienfuegos|22.19392|-80.66606|0
Tranquilidad|Cienfuegos|22.36667|-80.36667|0
Tranquilidad|Cienfuegos|22.35|-80.36667|0
Tres Hermanas|Cienfuegos|22.33333|-80.4|0
Tres Picos|Cienfuegos|22.15|-80.65|0
Tres Picos|Cienfuegos|22.38297|-80.45036|0
Trujillo|Cienfuegos|22.20942|-80.45971|0
Tuero|Cienfuegos|22.4538|-80.70583|0
Tumba Cazuela|Cienfuegos|22.31968|-80.45692|0
Turquino|Cienfuegos|22.42693|-80.50814|0
Valdecilla|Cienfuegos|22.31667|-80.76667|0
Vaquería|Cienfuegos|22.2|-80.31667|0
Vega Vieja|Cienfuegos|22.0721|-80.32423|0
Vegueta|Cienfuegos|22.03636|-80.17252|0
Veguita|Cienfuegos|21.99121|-80.32324|0
Veguitas|Cienfuegos|22.10802|-80.32202|0
Venero Viejo|Cienfuegos|22.43333|-80.71667|0
Venero de San José|Cienfuegos|22.41667|-80.71667|0
Venta de Río|Cienfuegos|22.21631|-80.46375|0
Victoria|Cienfuegos|22.41667|-80.8|0
Victoria|Cienfuegos|22.33333|-80.76667|0
Violeta|Cienfuegos|22.4|-80.8|0
Violeta|Cienfuegos|22.40146|-80.78059|0
Violeta Vieja|Cienfuegos|22.4|-80.8|0
Vista Alegre|Cienfuegos|22.41667|-80.35|0
Vista Alegre|Cienfuegos|22.25545|-80.35682|0
Vista Alegre|Cienfuegos|22.12324|-80.26078|0
Vista Hermosa|Cienfuegos|22.23333|-80.4|0
Vista Hermosa|Cienfuegos|22.54211|-80.41105|0
Vista Hermosa|Cienfuegos|22.1992|-80.788|0
Vía Estrecha|Cienfuegos|22.30472|-80.32128|0
Yaguanabo Arriba|Cienfuegos|21.89153|-80.1907|0
Yaguaramas|Cienfuegos|22.25451|-80.72196|0
Yara|Cienfuegos|22.23748|-80.50885|0
Yumurí|Cienfuegos|22.44473|-80.29203|0
Zambrana|Cienfuegos|22.3|-80.83333|0
Brisas del Mar|Cuba|23.01667|-82.75833|0
Acueducto Dos|Granma|20.13775|-77.00654|0
Aguacatico|Granma|19.95216|-77.15422|0
Aguas Blancas|Granma|20.15491|-76.40009|0
Aguas Verdes|Granma|20.60105|-76.86752|0
Aguilera|Granma|20.3|-76.78333|0
Alegría de Pío|Granma|19.89889|-77.51439|0
Algodonal|Granma|20.35|-77.03333|0
Ali Caletón|Granma|19.91095|-77.22633|0
Almacigón|Granma|19.9804|-77.38069|0
Almendral|Granma|20.08843|-76.68061|0
Alto Piedra|Granma|20.30154|-76.7848|0
Alto de Chíquero|Granma|20.46162|-76.90734|0
Alto de Jó|Granma|20.11407|-77.29448|0
Alto de Maguaro|Granma|20.16507|-76.68925|0
Alto de Piedra|Granma|19.96988|-77.60601|0
Alto del Aguacate|Granma|19.99124|-77.39865|0
Alto del Oro|Granma|20.11364|-76.581|0
Angostura|Granma|20.58333|-77.06667|0
Angostura|Granma|20.23216|-76.78872|0
Angostura|Granma|20.17012|-76.98838|0
Antonio Maceo|Granma|20.05|-76.96667|0
Antonio Maceo|Granma|20.28711|-76.73304|0
Antón Sánchez|Granma|20.18333|-76.98333|0
Antón Sánchez|Granma|20.16667|-77.23333|0
Antón Sánchez|Granma|20.1689|-76.95226|0
Apolinao|Granma|20.05552|-77.46242|0
Arias|Granma|20.3|-76.55|0
Arroyo Blanco|Granma|20.26998|-76.47285|0
Arroyo Blanco|Granma|20.25|-76.48333|0
Arroyo Colorado|Granma|20.17596|-76.42132|0
Arroyo Hondo|Granma|20.34878|-76.45001|0
Arroyo Prieto|Granma|20.41667|-77.83333|0
Arroyo Prieto|Granma|20.21627|-76.8029|0
Arroyo San Rafael|Granma|20.50944|-76.77472|0
Arroyo Seco|Granma|20.34686|-76.70431|0
Arroyón|Granma|20.07857|-76.98062|0
Arroyón de Guamá Arriba|Granma|20.17399|-76.55898|0
Arroyón de Valenzuela|Granma|20.16888|-76.66428|0
Arroz|Granma|20.35|-76.93333|0
Astray|Granma|20.48333|-76.78333|0
Aurora Dos|Granma|20.15459|-77.02168|0
Aurora Uno|Granma|20.1245|-77.01511|0
Babiney|Granma|20.49845|-76.50557|0
Babiney|Granma|20.49835|-76.50641|0
Baire Abajo|Granma|20.38611|-76.28333|0
Bajo Largo|Granma|20.06984|-77.01761|0
Balazos|Granma|20.01667|-77.43333|0
Banco Abajo|Granma|20.11372|-76.77976|0
Banco Arriba|Granma|20.10673|-76.79186|0
Bandera|Granma|20.08778|-77.1662|0
Barrabá|Granma|20.22357|-76.53154|0
Barranca Colorada|Granma|20.58861|-76.57444|0
Barranca Honda|Granma|19.92903|-77.20221|0
Barrancas|Granma|20.30062|-76.81146|0
Barrio de Oro|Granma|19.97278|-77.42867|0
Bartolomé Masó|Granma|20.16657|-76.94395|53024
Batey Victoria|Granma|20.00468|-77.49529|0
Batey Zayas|Granma|20.06477|-77.5207|0
Batey del Medio|Granma|20.33892|-76.76421|0
Bayamito|Granma|20.09574|-76.49448|0
Bayamo|Granma|20.37368|-76.64272|192632
Bayate|Granma|20.12317|-77.13088|0
Bayate|Granma|20.3393|-76.92132|0
Bayates|Granma|20.33333|-76.91667|0
Becerro|Granma|20.31692|-76.81547|0
Bejuquero|Granma|20.35028|-76.82455|0
Bejuquero|Granma|20.1627|-76.52529|0
Belic|Granma|19.95747|-77.6576|0
Berraco|Granma|20.06944|-76.86382|0
Bertot|Granma|20.33333|-77.0|0
Biajaca|Granma|20.1|-77.01825|0
Biajaca Abajo|Granma|20.12173|-77.04479|0
Bihuela|Granma|20.16015|-76.93031|0
Blanca Rosa|Granma|19.98132|-77.43282|0
Blanquizal|Granma|20.45127|-76.77207|0
Blanquizal|Granma|20.34475|-77.08348|0
Blanquizal|Granma|20.08637|-77.50763|0
Boca de Cilantro|Granma|19.99667|-77.3284|0
Boca del Salto|Granma|20.07034|-76.9311|0
Boca del Toro|Granma|19.86632|-77.44279|0
Bombón|Granma|20.21746|-76.50712|0
Boniato|Granma|19.93861|-77.27639|0
Boquerón|Granma|20.31667|-76.98333|0
Boquerón|Granma|20.3|-76.96667|0
Boquerón|Granma|20.37554|-76.68731|0
Botijal|Granma|20.18333|-76.95|0
Brasil Arriba|Granma|20.08007|-77.29088|0
Brazo Chiquito|Granma|20.13458|-76.84736|0
Brazo Seco|Granma|20.0345|-77.48498|0
Brazo Seco|Granma|19.9357|-77.42568|0
Brazo de Buey|Granma|20.13164|-76.70188|0
Brazo de los Indios|Granma|20.56667|-76.93333|0
Brazón Arriba|Granma|20.06366|-76.9159|0
Brizuelas|Granma|20.13694|-77.18619|0
Buenavista|Granma|20.15|-76.4|0
Buenavista|Granma|19.90861|-77.14139|0
Buey Arriba|Granma|20.17153|-76.75647|0
Buey de Gallego|Granma|20.36031|-76.95401|0
Buey del Gallego|Granma|20.36037|-76.9538|0
Bueycito|Granma|20.23796|-76.77223|0
Bélgica|Granma|20.48902|-76.39375|0
Cabagán|Granma|20.21475|-76.95318|0
Cabagán la Arenera|Granma|20.2135|-76.95353|0
Cabeza de Agua|Granma|19.99959|-77.40189|0
Cabezada|Granma|20.60163|-77.05753|0
Cabezada|Granma|20.35094|-76.86271|0
Cabezada|Granma|20.60195|-77.05604|0
Cabo Cruz|Granma|19.84116|-77.72677|0
Cacaito|Granma|20.17585|-76.5733|0
Caguayrán|Granma|20.07492|-77.4301|0
Calabazar Arriba|Granma|20.2906|-76.46341|0
Calambrosio|Granma|20.1967|-76.96592|0
Calicito|Granma|20.25123|-77.20155|0
California|Granma|20.08087|-76.78672|0
Callahacas|Granma|20.10053|-77.25651|0
Camagüeycito|Granma|20.72104|-77.06406|0
Camarón Grande|Granma|19.893|-77.08097|0
Camilo Cienfuegos|Granma|20.61531|-76.78529|0
Campechuela|Granma|20.23272|-77.27949|25069
Canabacoa|Granma|20.20103|-76.83623|0
Canaria Abajo|Granma|20.13844|-76.42946|0
Canaria Arriba|Granma|20.12795|-76.42921|0
Candonga|Granma|20.31269|-76.98488|0
Caney Abajo|Granma|20.12965|-77.35633|0
Caoba|Granma|19.88669|-77.39151|0
Caobas Nuevas|Granma|20.41667|-76.98333|0
Caonao|Granma|20.28675|-76.82217|0
Caporeta|Granma|20.3852|-77.04372|0
Caridad|Granma|20.50222|-76.53333|0
Caridad|Granma|20.15|-77.2|0
Caridad|Granma|20.46667|-76.86667|0
Caridad|Granma|20.3|-77.08333|0
Caridad de Mota|Granma|19.9763|-77.12601|0
Carlos Coello|Granma|20.31895|-77.06178|0
Carolina|Granma|19.98019|-77.54892|0
Casa de Piedras|Granma|20.05261|-76.91962|0
Casa de Teja|Granma|20.1|-77.43333|0
Casañas|Granma|20.36219|-76.66529|0
Casero|Granma|20.16267|-77.20921|0
Casibacoa|Granma|20.47077|-76.67182|0
Casimiro|Granma|20.4932|-76.76319|0
Castellano Abajo|Granma|20.07849|-77.15353|0
Castellano Arriba|Granma|20.06603|-77.15208|0
Castro|Granma|20.05437|-77.49889|0
Caureje|Granma|20.46522|-76.69682|0
Cautillo|Granma|20.26667|-76.43333|0
Cautillo|Granma|20.34133|-76.51935|0
Cautillo Abajo|Granma|20.43333|-76.6|0
Cautillo Abajo|Granma|20.52564|-76.56459|0
Cauto Cristo|Granma|20.55711|-76.47273|21159
Cauto Embarcadero|Granma|20.53869|-76.82225|0
Cauto La Yaya|Granma|20.54568|-76.37615|0
Cauto Travesía|Granma|20.49269|-76.22394|0
Cauto del Paso|Granma|20.58351|-76.76366|0
Cayagasa|Granma|20.4|-76.78333|0
Cayamas|Granma|20.55505|-76.88382|0
Cayo Espino|Granma|20.12967|-77.05389|0
Cayo Espino|Granma|20.12558|-77.05375|0
Cayo Grande|Granma|20.43692|-76.96607|0
Cayo Jicotea|Granma|20.75|-77.26667|0
Cayo Largo|Granma|20.34821|-76.68003|0
Cayo Ratones|Granma|20.38528|-76.96224|0
Cayo Redondo|Granma|20.38333|-77.0|0
Cayo Redondo|Granma|20.18333|-76.71667|0
Cayo Redondo|Granma|20.29723|-77.01847|0
Caña|Granma|20.31667|-77.08333|0
Caña Amarga|Granma|19.91663|-77.50882|0
Caña Brava|Granma|20.08979|-76.75857|0
Cañada Honda|Granma|20.33994|-77.00279|0
Cañamazo|Granma|20.18102|-76.41531|0
Cebadero Cinco|Granma|20.56361|-76.39389|0
Cebolla Blanca|Granma|20.12044|-76.44869|0
Ceferina|Granma|20.09501|-77.4549|0
Ceiba|Granma|20.1|-77.08333|0
Ceiba Caridad|Granma|20.29946|-77.10712|0
Ceiba Caridad Cantera|Granma|20.30348|-77.11668|0
Ceiba Hueca|Granma|20.21964|-77.32518|0
Ceiba Hueca Arriba|Granma|20.19568|-77.31553|0
Ceibabo|Granma|19.99598|-77.54736|0
Cerro Adentro|Granma|20.15825|-76.98445|0
Chapala|Granma|20.37669|-77.02005|0
Charco Prieto|Granma|20.13864|-76.57112|0
Charco Redondo|Granma|20.26168|-76.42642|0
Charco Redondo|Granma|20.26161|-76.42714|0
Chicolongo|Granma|20.12107|-76.49372|0
Cholonguito|Granma|20.63333|-76.91667|0
Chorrera|Granma|20.39801|-77.00763|0
Chucho Reyes|Granma|20.12453|-77.43569|0
Cienaguilla|Granma|20.08964|-77.15375|0
Cienfuegos|Granma|20.31667|-76.51667|0
Cinco Palmas|Granma|19.99043|-77.3112|0
Cintra|Granma|20.11928|-77.4755|0
Cintro|Granma|20.13333|-77.26667|0
Cirugía|Granma|20.10134|-76.71575|0
Ciudad Escolar Camilo Cienfuegos|Granma|20.06667|-77.01667|0
Ciudad Pesquera|Granma|20.35|-77.1|0
Ciudad Pesquera|Granma|20.32694|-77.14889|0
Ciudad Pesquera Pescadores de Pilón|Granma|19.88333|-77.33333|0
Coboa|Granma|20.28726|-76.98712|0
Coco Adentro|Granma|20.25315|-76.9489|0
Cocos|Granma|20.52417|-76.71694|0
Colorado|Granma|20.07357|-77.43968|0
Colón|Granma|20.06249|-76.51538|0
Congo|Granma|20.28333|-77.13333|0
Copal|Granma|19.91153|-77.45567|0
Corcobao|Granma|19.8816|-77.41698|0
Corojito|Granma|20.21667|-77.2|0
Corojito|Granma|20.2251|-76.7387|0
Corojito|Granma|20.02531|-77.11902|0
Corona|Granma|19.91598|-77.28083|0
Corral Bueycito|Granma|20.25|-76.76667|0
Corralillo|Granma|20.11978|-77.19555|0
Corralillo Abajo|Granma|20.25017|-76.49499|0
Corralillo Arriba|Granma|20.2351|-76.48045|0
Corralillo Centro|Granma|20.24243|-76.48664|0
Corralillo Vivero|Granma|20.25904|-76.50662|0
Corralito Abajo|Granma|20.39109|-76.90997|0
Corralito Arriba|Granma|20.39692|-76.90096|0
Correa Abajo|Granma|20.24789|-76.62156|0
Correa Arriba|Granma|20.23154|-76.62544|0
Cotea|Granma|20.23333|-76.86667|0
Cruce Peralejo|Granma|20.28333|-76.68333|0
Cruce de Figueredo|Granma|20.33734|-76.57751|0
Cruce de la Plata|Granma|20.12754|-76.58014|0
Cruz Alta|Granma|20.34594|-76.43118|0
Cuatillo|Granma|20.54476|-76.57355|0
Cuatro Caminos|Granma|20.26667|-77.13333|0
Cuatro Caminos|Granma|20.25204|-76.88416|0
Cuatro Caminos|Granma|20.2747|-76.44728|0
Cuatro Vientos|Granma|20.54641|-76.75988|0
Cubeña Dos|Granma|20.14599|-77.32715|0
Cubeñas|Granma|20.15889|-77.33391|0
Cuchillo|Granma|20.10035|-77.48243|0
Cuchillo Abajo|Granma|20.09893|-77.49162|0
Cuentas Claras|Granma|20.30057|-77.0772|0
Cueva de Guisa|Granma|20.15|-76.43333|0
Cujabo|Granma|20.24949|-76.81323|0
Cupey|Granma|20.33333|-76.51667|0
Cupeycito|Granma|20.34791|-76.51841|0
Curamagüey|Granma|20.0672|-77.23192|0
Curva La Escondida|Granma|20.25871|-77.193|0
Céspedes|Granma|20.3|-76.76667|0
Dagamal|Granma|20.12591|-76.93011|0
Derecho de Caridad|Granma|19.987|-77.11582|0
Descantilados|Granma|19.96262|-77.09211|0
Dominica|Granma|19.95209|-77.48031|0
Dos Amigos|Granma|20.43333|-76.8|0
Dos Bocas|Granma|19.90177|-77.38215|0
Dos Bocas|Granma|19.98871|-77.24806|0
Dos Bocas de Cardero|Granma|19.98987|-77.25092|0
Dos Bocas de Tana|Granma|20.05797|-77.33262|0
Dos Grúas|Granma|20.14148|-76.94657|0
Dos Mareas|Granma|20.11853|-77.46585|0
Dos Ríos|Granma|20.47305|-76.27213|0
Dos Ríos|Granma|20.4725|-76.27139|0
Doña Juana|Granma|20.09878|-77.34511|0
Durán|Granma|19.94653|-77.4269|0
El Aguacata|Granma|19.98416|-77.40522|0
El Aguacate|Granma|20.06317|-77.09883|0
El Aguacate|Granma|20.2417|-76.53274|0
El Aguacate|Granma|20.64961|-76.76045|0
El Ajial|Granma|20.04428|-76.76373|0
El Ají|Granma|20.0775|-77.27056|0
El Ají Viejo|Granma|19.96709|-77.06462|0
El Ají de Juana|Granma|19.94928|-77.05569|0
El Almirante|Granma|20.3384|-76.6379|0
El Almirante|Granma|20.33611|-76.6375|0
El Alto|Granma|20.36667|-77.08333|0
El Aurelio|Granma|20.07698|-77.49785|0
El Bejuco|Granma|20.56276|-76.97444|0
El Bolo-Cencerro|Granma|20.31153|-76.45495|0
El Cacao|Granma|20.08388|-76.91874|0
El Cacao|Granma|20.27521|-76.42913|0
El Caidizo|Granma|20.1793|-76.44752|0
El Caimito|Granma|20.62954|-76.81244|0
El Caimito|Granma|20.42419|-76.30593|0
El Caimito|Granma|20.36896|-76.93915|0
El Calabazar|Granma|20.28333|-76.46667|0
El Camello|Granma|19.98333|-77.01667|0
El Cao|Granma|20.21667|-76.8|0
El Carmen|Granma|20.35686|-76.71126|0
El Carnero|Granma|20.40833|-77.01097|0
El Catorce|Granma|20.6718|-76.8776|0
El Caño|Granma|20.3516|-77.06892|0
El Cedro|Granma|20.36617|-76.37087|0
El Cedrón|Granma|20.0459|-77.3567|0
El Cepillo|Granma|20.24131|-76.4103|0
El Cero|Granma|20.69895|-76.88303|0
El Cerro|Granma|20.14076|-76.96598|0
El Chicharrón|Granma|19.94615|-77.57847|0
El Chicharrón del Macho|Granma|19.94634|-77.57851|0
El Chino|Granma|20.08333|-77.2|0
El Chungo|Granma|20.43771|-76.68924|0
El Cielo|Granma|20.21902|-76.53911|0
El Ciruelo|Granma|19.96067|-77.39225|0
El Co|Granma|20.45225|-76.42566|0
El Cobrero|Granma|20.17675|-76.47666|0
El Cobrero|Granma|20.65653|-76.63223|0
El Coco|Granma|20.25598|-76.93917|0
El Coco|Granma|20.21667|-76.81667|0
El Coco|Granma|20.45694|-76.42278|0
El Coco|Granma|20.1693|-76.48243|0
El Congo|Granma|20.27008|-77.13893|0
El Congrí|Granma|20.23874|-76.52759|0
El Congrís|Granma|20.09455|-77.47173|0
El Corojal|Granma|20.4377|-76.61191|0
El Corojo|Granma|20.21667|-76.58333|0
El Corojo|Granma|20.12326|-77.27993|0
El Corojo|Granma|19.9987|-77.32149|0
El Cristo|Granma|20.04801|-76.93363|0
El Cuatro|Granma|20.12926|-76.53893|0
El Cucán|Granma|20.34707|-76.39893|0
El Culebro|Granma|20.50897|-76.67287|0
El Cupey|Granma|20.31551|-76.79996|0
El Cítrico|Granma|20.33664|-76.38897|0
El Delirio|Granma|20.51667|-76.41667|0
El Descanso|Granma|20.25|-76.61667|0
El Descanso|Granma|20.22233|-77.05681|0
El Diablo|Granma|20.06667|-76.51667|0
El Diamante|Granma|20.31419|-76.4691|0
El Diamante|Granma|20.21967|-76.62561|0
El Diecisiete de las Mil Nueve|Granma|20.69797|-76.86099|0
El Diez y Seis de las Mil Nueve|Granma|20.67019|-76.83614|0
El Doce|Granma|20.64124|-76.90213|0
El Doce de Ovejuela|Granma|20.5119|-77.01214|0
El Dorado|Granma|20.26318|-76.74166|0
El Dátil|Granma|20.31067|-76.6476|0
El Entronque|Granma|20.15273|-77.24682|0
El Espino|Granma|20.3944|-76.94616|0
El Este|Granma|19.95417|-77.6161|0
El Franco Arriba|Granma|20.10628|-76.47469|0
El Frío|Granma|19.98221|-76.97797|0
El Gigante|Granma|20.01667|-77.05|0
El Granizo|Granma|20.32695|-76.38156|0
El Guaimaro|Granma|19.90188|-77.50928|0
El Guanal|Granma|20.51667|-76.9|0
El Guano|Granma|19.93614|-77.67398|0
El Guao|Granma|20.39054|-76.40221|0
El Guayabal|Granma|20.18333|-76.88333|0
El Gurugú|Granma|20.33341|-76.70675|0
El Guáimaro|Granma|19.96308|-77.4033|0
El Hondón|Granma|19.99692|-77.59871|0
El Horno|Granma|20.30738|-76.5653|0
El Horno Abajo|Granma|20.32709|-76.56973|0
El Ingenito|Granma|20.31912|-76.58336|0
El Jabao|Granma|20.11541|-77.45596|0
El Jagüey|Granma|20.26978|-76.48033|0
El Jagüey|Granma|20.08968|-77.41394|0
El Jardín|Granma|20.4873|-76.44259|0
El Jardín|Granma|20.5112|-76.85363|0
El Jardín|Granma|20.26179|-77.19189|0
El Jardín de Miradero|Granma|20.56208|-76.83544|0
El Jatal|Granma|20.42284|-76.36446|0
El Jibaro|Granma|20.17481|-76.63724|0
El Jibaro|Granma|19.96721|-77.59786|0
El Jigüe|Granma|20.17196|-76.57702|0
El Jíbaro|Granma|20.08328|-77.31721|0
El Jíbaro Abajo|Granma|20.07923|-77.03689|0
El Jíbaro Arriba|Granma|20.06177|-77.04079|0
El Júcaro|Granma|19.93416|-77.67537|0
El Lauten|Granma|20.31499|-76.89469|0
El Maceo|Granma|20.39326|-76.67148|0
El Macho|Granma|20.22311|-76.54277|0
El Macío|Granma|19.895|-77.03452|0
El Macío|Granma|20.13219|-76.76058|0
El Maicito|Granma|19.90704|-77.46061|0
El Mamey|Granma|19.91876|-77.41943|0
El Mango|Granma|20.55611|-76.98584|0
El Manguito|Granma|20.03569|-77.43624|0
El Manguito|Granma|20.054|-76.6867|0
El Marabú|Granma|20.15459|-76.93715|0
El Martillo|Granma|20.18333|-77.38333|0
El Mate|Granma|20.0587|-77.17191|0
El Molino|Granma|20.16667|-76.93333|0
El Naranjo|Granma|20.51844|-76.79671|0
El Naranjo|Granma|20.51868|-76.79695|0
El Naranjo|Granma|19.94837|-77.09415|0
El Naranjo|Granma|19.95786|-77.38119|0
El Naranjo|Granma|20.69495|-76.78886|0
El Oro de Guisa|Granma|20.09702|-76.61448|0
El Padrón|Granma|20.40416|-76.6029|0
El Palenque|Granma|20.35667|-76.70944|0
El Palenque|Granma|20.1575|-76.41029|0
El Palmar|Granma|20.66152|-76.74386|0
El Palmar|Granma|20.19584|-76.97346|0
El Palo|Granma|20.23149|-76.85725|0
El Panteón|Granma|20.46428|-76.25768|0
El Paraíso|Granma|20.21149|-76.96631|0
El Piñal|Granma|20.31311|-77.13131|0
El Plátano|Granma|20.48333|-76.45|0
El Plátano|Granma|20.14048|-76.57442|0
El Plátano|Granma|19.93006|-77.44425|0
El Podrido|Granma|20.15687|-76.86887|0
El Podrido Arriba|Granma|20.15499|-76.86243|0
El Pontón|Granma|20.65381|-76.82173|0
El Pontón|Granma|20.12301|-76.89588|0
El Porvenir|Granma|20.10362|-77.25857|0
El Potrero|Granma|20.6|-76.88333|0
El Pozón|Granma|20.24181|-77.0848|0
El Pozón|Granma|20.17133|-76.83736|0
El Puente|Granma|20.31626|-77.04971|0
El Puntico|Granma|20.21049|-77.27018|0
El Queso|Granma|20.16583|-76.45109|0
El Ranchón|Granma|20.29345|-77.16149|0
El Ranchón|Granma|20.29351|-77.16214|0
El Raudal|Granma|20.19062|-76.446|0
El Rayo|Granma|20.06288|-77.29609|0
El Realengo|Granma|20.18811|-77.34633|0
El Recreo|Granma|20.60002|-76.45016|0
El Remate|Granma|20.33223|-77.00267|0
El Reparto|Granma|20.35914|-76.81548|0
El Roble|Granma|19.97476|-76.99431|0
El Rocío|Granma|20.26304|-76.63689|0
El Rosario|Granma|19.92165|-77.05135|0
El Salado|Granma|20.65069|-76.86816|0
El Salvial|Granma|20.66694|-76.64842|0
El Seis de Santa Rosa|Granma|20.62515|-76.86648|0
El Seis de la Playa|Granma|20.57731|-76.94929|0
El Siete|Granma|20.12709|-76.51745|0
El Sitio|Granma|20.35729|-77.04721|0
El Sitio|Granma|20.35636|-77.04878|0
El Soldado|Granma|20.17552|-76.63708|0
El Sombrero|Granma|20.5648|-76.53371|0
El Sordo|Granma|20.20294|-76.50987|0
El Tamarindo|Granma|20.35925|-76.56949|0
El Tigre|Granma|20.22186|-76.60016|0
El Tres|Granma|20.13903|-76.52373|0
El Tres de Santa Rosa|Granma|20.62376|-76.90352|0
El Tres de la Playa|Granma|20.57481|-76.95377|0
El Uvero|Granma|20.34951|-77.06124|0
El Vizcaíno|Granma|20.2159|-77.30838|0
El Yarey|Granma|20.6027|-76.96595|0
El Yarey|Granma|20.03223|-77.17493|0
El Yayal|Granma|20.10861|-76.54227|0
El Último|Granma|19.86667|-77.36667|0
Emiliano Reyes|Granma|20.28622|-76.82963|0
Entrada Jiguaní Arriba|Granma|20.3573|-76.41894|0
Entrada Núñez|Granma|19.97603|-77.42247|0
Entrada San Antonio|Granma|20.32688|-77.0683|0
Entrada a La Demajagua|Granma|20.26342|-77.16706|0
Entrada de Guamo|Granma|20.66023|-76.88385|0
Entronque de Bueycito|Granma|20.29187|-76.77149|0
Entronque de Guisa|Granma|20.34781|-76.58702|0
Escondida|Granma|20.1|-77.45|0
Esperanza|Granma|20.01667|-77.06667|0
Esperanza|Granma|20.35|-77.06667|0
Espinosa|Granma|20.00635|-77.3913|0
Estacadero|Granma|19.96286|-77.51913|0
Estancias|Granma|20.16667|-76.55|0
Estancias de El Ají|Granma|19.98306|-77.05944|0
Estrada|Granma|19.90261|-77.3563|0
Estrada|Granma|20.4|-76.53333|0
Etibucabo|Granma|20.35|-77.05|0
Fabiancito|Granma|20.2|-77.2|0
Facsas|Granma|20.33819|-77.07616|0
Fajardo|Granma|20.55139|-76.71528|0
Falda del Gigante|Granma|20.15125|-76.44692|0
Fernando Echenique|Granma|20.55562|-76.90191|0
Flora|Granma|20.45665|-76.24726|0
Flora|Granma|20.49252|-76.67804|0
Fortrich|Granma|20.15|-77.23333|0
Frío de Naguas|Granma|20.10435|-76.8714|0
Fustete|Granma|20.10106|-77.10197|0
Gabiro Arriba|Granma|20.03831|-77.01731|0
Gabriel Cisneros|Granma|20.05|-77.35|0
Gallardo|Granma|20.31088|-76.52566|0
Garata Abajo|Granma|20.17459|-77.06676|0
Garata Arriba|Granma|20.17003|-77.03146|0
García|Granma|20.55|-76.46667|0
Gertrudis|Granma|20.31667|-77.13333|0
Gibraltar|Granma|20.17317|-76.54478|0
Gloria|Granma|20.0162|-77.54042|0
Gobiro|Granma|20.03333|-76.96667|0
González|Granma|20.63889|-76.50083|0
González|Granma|20.11667|-77.23333|0
González|Granma|20.65|-76.55|0
Gorito|Granma|20.07853|-77.45666|0
Grito de Yara|Granma|20.61613|-76.77521|0
Guabeje|Granma|20.11667|-77.08333|0
Guabeje Arriba|Granma|20.10587|-77.0698|0
Guaicaje|Granma|19.94766|-77.37565|0
Guaimaral|Granma|20.04538|-77.5613|0
Guaimaral|Granma|20.06212|-77.40685|0
Guaimarón|Granma|20.04894|-77.50799|0
Guairajal|Granma|20.0459|-77.26796|0
Guajacabito|Granma|20.42163|-76.95122|0
Guamito|Granma|20.59971|-76.94978|0
Guamo|Granma|20.61581|-76.96039|0
Guamo|Granma|20.0344|-77.11593|0
Guamo Viejo|Granma|20.58113|-76.93655|0
Guamá|Granma|20.18975|-76.56538|0
Guanito|Granma|20.01372|-77.59668|0
Guanito el Granma|Granma|20.0|-77.58333|0
Guanábana|Granma|20.3|-76.5|0
Guarajabo|Granma|20.1075|-77.47156|0
Guasacamá|Granma|20.11549|-77.30058|0
Guasimabo|Granma|20.18239|-76.92149|0
Guasimal Abajo|Granma|20.30403|-77.15475|0
Guasimal Arriba|Granma|20.30111|-77.14705|0
Guasimilla|Granma|20.17665|-76.98728|0
Guasimilla|Granma|20.48662|-76.71494|0
Guasimilla|Granma|20.60754|-77.04311|0
Guasimilla Arriba|Granma|20.1347|-76.84728|0
Guativere|Granma|20.29905|-76.95962|0
Guayabal|Granma|20.13521|-77.03999|0
Guisa|Granma|20.25606|-76.53914|18408
Gúa|Granma|20.11875|-77.19621|0
Habana de Buena Vista|Granma|20.15744|-76.40987|0
Hacienda Campechuela|Granma|20.2|-77.26667|0
Hatico|Granma|20.3|-76.7|0
Hato Abajo|Granma|20.45545|-76.66943|0
Hato Nuevo|Granma|20.43959|-76.3305|0
Haytial|Granma|20.21731|-77.34279|0
Hermanos Lottys|Granma|20.45224|-76.65942|0
Hermanos Reyes|Granma|20.30716|-76.82751|0
Hogar Infantil|Granma|20.3|-77.01667|0
Horacio Rodríguez|Granma|20.30327|-77.02076|0
Horno Arriba|Granma|20.30409|-76.55449|0
Horno de Cal|Granma|20.49028|-76.54124|0
Horqueta|Granma|20.35|-76.58333|0
Hoyo de Pipa|Granma|20.25583|-76.56583|0
Humilladero|Granma|20.35|-76.76667|0
Humilladero|Granma|20.31826|-76.78281|0
Hícotea|Granma|20.17655|-76.78573|0
Ingenio Viejo|Granma|20.56253|-76.4042|0
Isla de Cuba|Granma|20.43379|-76.56826|0
Israel Licea|Granma|20.21667|-77.15|0
Israel Licea|Granma|20.23485|-77.22037|0
Jabaco|Granma|20.51528|-76.68889|0
Jagua|Granma|20.03917|-77.51056|0
Jagua Ampliación|Granma|20.00833|-77.54056|0
Jagua Dos|Granma|20.04493|-77.53204|0
Jagua Uno|Granma|20.04592|-77.54857|0
Jagüeycito|Granma|20.11283|-77.11684|0
Jagüeyes|Granma|20.36667|-76.85|0
Jagüeyes Sur|Granma|20.35|-76.81667|0
Jardín de Sabana Nueva|Granma|20.34578|-77.04154|0
Jesús María|Granma|20.46222|-76.5475|0
Jesús Pérez|Granma|20.07078|-76.52508|0
Jibacoa|Granma|20.33333|-77.15|0
Jibacoa|Granma|20.2|-77.03333|0
Jiguaní|Granma|20.36839|-76.42905|41106
Jiguaní Arriba|Granma|20.3386|-76.41223|0
Jimaru|Granma|20.4719|-76.51708|0
Jiménez|Granma|20.23939|-76.7445|0
Jobal Abajo|Granma|20.11428|-76.98705|0
Jobo Dulce|Granma|20.14513|-76.58275|0
Jobo Ladeado|Granma|20.01953|-77.3457|0
Jobosí|Granma|20.26188|-76.95719|0
José Martí|Granma|20.24444|-76.96094|0
Juan Cañas Entronque|Granma|20.3|-76.76667|0
Juan Guerra|Granma|20.59243|-77.08701|0
Juan Hernández|Granma|20.56426|-76.49003|0
Juan Lorenzo|Granma|20.21338|-76.67175|0
Juan Manuel Márquez|Granma|19.9985|-77.5108|0
Juan Pérez|Granma|20.00361|-77.57086|0
Juan Simón|Granma|20.31667|-76.98333|0
Juana|Granma|20.00466|-77.03994|0
Jucaibama|Granma|20.32662|-76.75428|0
Jucarito|Granma|20.70256|-76.90052|0
Julia|Granma|20.33668|-76.79572|0
Julito|Granma|20.1926|-77.03847|0
Juraguá|Granma|20.41319|-76.96027|0
Jutía|Granma|20.40225|-77.06033|0
Jíbaros|Granma|20.0|-77.11667|0
Júcaro|Granma|20.58309|-77.10966|0
La Aduana|Granma|20.33586|-76.58091|0
La Aguada|Granma|20.31953|-76.76553|0
La Aguada|Granma|19.91417|-77.28967|0
La Alegría|Granma|20.35|-76.61667|0
La Alegría|Granma|19.94095|-77.35506|0
La América|Granma|20.46567|-76.33783|0
La Aplastada Abajo|Granma|20.19907|-76.44217|0
La Aplastada Arriba|Granma|20.19705|-76.43406|0
La Avispa|Granma|19.88683|-77.42316|0
La Bayamesa|Granma|20.42185|-76.66904|0
La Bayamesa|Granma|20.50743|-76.41705|0
La Bermeja|Granma|20.37548|-76.85784|0
La Bota|Granma|19.98867|-77.46813|0
La Campaña|Granma|20.47852|-76.45193|0
La Candelaria|Granma|20.27474|-76.66834|0
La Candelaria|Granma|20.37677|-76.95869|0
La Caridad|Granma|20.08333|-77.25|0
La Caridad|Granma|20.45888|-76.49423|0
La Caridad del Dátil|Granma|20.25157|-76.62969|0
La Carmen|Granma|20.06183|-77.4893|0
La Cartuja|Granma|20.56442|-76.79365|0
La Casualidad|Granma|20.2649|-76.42052|0
La Cañada|Granma|20.33912|-76.64994|0
La Ceba|Granma|20.3058|-76.90808|0
La Ceiba|Granma|20.26667|-76.7|0
La Centella|Granma|19.9411|-77.54824|0
La China|Granma|20.25999|-76.75193|0
La Ciega|Granma|20.21667|-76.63333|0
La Colorada|Granma|20.2028|-76.48916|0
La Concepción|Granma|20.4466|-76.50317|0
La Coya|Granma|20.47877|-76.92807|0
La Cristina|Granma|20.12637|-76.69697|0
La Cubana|Granma|20.18762|-76.83681|0
La Cuchilla|Granma|20.27612|-76.96571|0
La Curla|Granma|20.26667|-76.76667|0
La Curva|Granma|20.11007|-77.05299|0
La Curva|Granma|20.29389|-76.96008|0
La Demajagua|Granma|20.27992|-77.17979|0
La Dueña|Granma|20.26667|-76.75|0
La Durañona|Granma|19.90261|-77.33694|0
La Elvira|Granma|20.19119|-76.87232|0
La Ensenada|Granma|20.27222|-76.7388|0
La Ensenada de Tuabeque|Granma|20.27561|-76.74649|0
La Escondida|Granma|20.23237|-76.53081|0
La Escondida|Granma|20.12994|-77.45052|0
La Escondida|Granma|19.94608|-77.37774|0
La Escondida|Granma|20.2557|-77.1855|0
La Estrella|Granma|20.11499|-76.75525|0
La Estrellita|Granma|20.12763|-76.75866|0
La Fe|Granma|20.33333|-76.8|0
La Feria Abajo|Granma|20.09985|-76.60752|0
La Fortaleza|Granma|20.01513|-77.37798|0
La Fábrica|Granma|20.60895|-76.50925|0
La Gabina|Granma|20.50776|-76.80282|0
La Gigante|Granma|20.13521|-76.99321|0
La Gloria|Granma|20.07789|-77.25522|0
La Gloria|Granma|20.50091|-76.82429|0
La Guanábana|Granma|19.99408|-77.33058|0
La Güira|Granma|20.30417|-76.5166|0
La Güira|Granma|19.99234|-77.30302|0
La Güira|Granma|20.26746|-76.45384|0
La Güira|Granma|20.06425|-76.98819|0
La Habanita|Granma|20.02192|-77.08307|0
La Hacienda|Granma|20.36959|-76.65837|0
La Herradura|Granma|20.34353|-76.9305|0
La Isla|Granma|20.4|-76.91667|0
La Jagua|Granma|20.38267|-76.91857|0
La Jagüita|Granma|19.92671|-77.5938|0
La Jagüita|Granma|19.96519|-77.31072|0
La Jatia|Granma|20.52122|-76.30278|0
La Jatía|Granma|20.52162|-76.30284|0
La Jocuma|Granma|19.95705|-77.25917|0
La Josefa|Granma|20.50695|-76.73641|0
La Juanita|Granma|20.31462|-76.68244|0
La Juba del Agua|Granma|19.94644|-77.53076|0
La Junta|Granma|20.02958|-77.46173|0
La Junta|Granma|20.022|-77.46617|0
La Larga|Granma|20.08619|-77.14264|0
La Lima|Granma|20.4783|-76.61601|0
La Lomita|Granma|20.28485|-76.98891|0
La Luisa|Granma|20.5126|-76.49769|0
La Magdalena|Granma|20.34842|-76.67339|0
La Maguana|Granma|20.08552|-77.47987|0
La Manchuria|Granma|20.6854|-76.58596|0
La Manteca|Granma|19.9361|-77.41305|0
La Mariana|Granma|20.01897|-77.35801|0
La Mariposa|Granma|20.01667|-77.08333|0
La Marmolera|Granma|20.35048|-76.53506|0
La Miel|Granma|20.14213|-76.87773|0
La Militar|Granma|20.65665|-76.68423|0
La Montería|Granma|20.0424|-77.04736|0
La Mula|Granma|20.38333|-77.05|0
La Nenita|Granma|20.28718|-76.55829|0
La Norma|Granma|20.18558|-77.38204|0
La Otilia|Granma|20.15679|-76.75142|0
La Palmera|Granma|20.46639|-76.55183|0
La Pedrera|Granma|20.48945|-76.41338|0
La Penita|Granma|19.89842|-77.10796|0
La Perla|Granma|20.29206|-76.45273|0
La Piedra|Granma|20.43461|-76.64739|0
La Piedra|Granma|20.20459|-76.72427|0
La Piedra|Granma|19.96475|-77.43706|0
La Piedra|Granma|20.24101|-77.06889|0
La Pimienta|Granma|19.95621|-77.41141|0
La Pitucha|Granma|20.46331|-76.67905|0
La Piñuela|Granma|20.22999|-76.75058|0
La Plata|Granma|20.12099|-76.57588|0
La Plata|Granma|20.38708|-76.90216|0
La Platica|Granma|19.98679|-77.2783|0
La Punta|Granma|20.6308|-77.03507|0
La Pupa|Granma|20.40461|-76.66153|0
La Redonda|Granma|20.35|-76.73333|0
La Reforma|Granma|20.36257|-76.54628|0
La Represa|Granma|20.28215|-76.78938|0
La Represa|Granma|19.92052|-77.33057|0
La Ricardo|Granma|20.00606|-77.5203|0
La Rinconada|Granma|20.30699|-76.3984|0
La Rioja|Granma|20.20288|-76.79562|0
La Ripiá|Granma|20.03545|-77.486|0
La Rufina|Granma|20.34829|-77.07835|0
La Sabana|Granma|20.38254|-76.60987|0
La Sal|Granma|20.38333|-76.9|0
La Seis|Granma|20.55128|-76.49183|0
La Sierrita|Granma|20.08115|-77.37266|0
La Sierrita de Baja|Granma|20.18596|-76.87911|0
La Sierrita de Naguas|Granma|20.11432|-76.92859|0
La Soledad|Granma|20.2931|-76.43885|0
La Sombrilla|Granma|20.30659|-76.82283|0
La Sonora|Granma|20.56685|-76.59904|0
La Tapa|Granma|20.38333|-76.76667|0
La Te|Granma|20.69707|-76.83956|0
La Teodora|Granma|20.27044|-76.67148|0
La Teresa|Granma|20.34794|-76.81609|0
La Tres|Granma|20.60992|-76.48384|0
La Trinidad|Granma|20.38329|-76.58425|0
La Unión|Granma|20.38771|-76.56933|0
La Vega|Granma|20.05161|-77.27576|0
La Vega|Granma|20.43926|-76.66275|0
La Vega|Granma|20.3502|-76.41292|0
La Victoria|Granma|20.5035|-76.47459|0
La Victoria|Granma|20.03816|-77.30977|0
La Virgen|Granma|20.39702|-76.42952|0
La Vuelta|Granma|20.56389|-76.64861|0
La Vuelta|Granma|20.18333|-77.18333|0
La Vuelta|Granma|20.30149|-76.77214|0
La Vuelta|Granma|19.9231|-77.45042|0
La Vuelta del Caño|Granma|20.33333|-77.08333|0
La Yaya|Granma|20.55|-76.36667|0
Laguna|Granma|20.3|-76.56667|0
Laguna Blanca|Granma|20.3825|-76.685|0
Lajita|Granma|20.43333|-76.91667|0
Las Américas|Granma|20.18698|-77.39871|0
Las Cabezas|Granma|20.3163|-76.43439|0
Las Cajas|Granma|19.95531|-77.34546|0
Las Cajas de Agua|Granma|20.22895|-76.43545|0
Las Cajitas|Granma|20.23911|-76.46096|0
Las Calabazas|Granma|20.11065|-76.59705|0
Las Candelarias|Granma|20.28874|-77.12516|0
Las Caobas|Granma|20.41272|-76.97527|0
Las Carreras|Granma|20.2|-76.45|0
Las Casimbas|Granma|19.97427|-77.60494|0
Las Coloradas|Granma|19.92553|-77.68459|0
Las Criollas|Granma|19.98913|-77.22955|0
Las Cruces|Granma|20.0995|-77.44148|0
Las Cuevas del Frío|Granma|20.08927|-76.8789|0
Las Delicias|Granma|20.13937|-76.95307|0
Las Delicias|Granma|20.14794|-77.06915|0
Las Delicias|Granma|20.07285|-77.3459|0
Las Espinas|Granma|20.58682|-76.56268|0
Las Guásimas|Granma|19.90256|-77.45179|0
Las Guásimas|Granma|20.10411|-76.70346|0
Las Lagunas|Granma|20.01548|-77.20174|0
Las Lagunas|Granma|20.14692|-76.55932|0
Las Lajitas|Granma|20.0174|-77.40205|0
Las Llamadas|Granma|20.20861|-77.18016|0
Las Llanadas de Buey|Granma|20.18333|-76.75|0
Las Majaguas|Granma|20.1771|-76.53375|0
Las Malangas|Granma|20.03359|-77.11634|0
Las Manacas|Granma|20.19801|-76.50235|0
Las Mangas|Granma|20.42905|-76.66835|0
Las Marinas|Granma|20.26667|-76.96667|0
Las Marías|Granma|20.38333|-76.75|0
Las Marías|Granma|20.66401|-76.61746|0
Las Mayitas|Granma|20.62736|-76.80242|0
Las Mercedes|Granma|20.08333|-76.9|0
Las Mercedes|Granma|20.06735|-77.00356|0
Las Minas|Granma|20.18333|-76.98333|0
Las Mochas|Granma|20.27592|-77.02591|0
Las Muchachas|Granma|20.15094|-77.29561|0
Las Muchachas|Granma|20.13333|-77.3|0
Las Nenas|Granma|20.11189|-76.69915|0
Las Novillas|Granma|20.32061|-77.0555|0
Las Nueces Abajo|Granma|20.09237|-76.51209|0
Las Obas|Granma|20.36667|-77.06667|0
Las Ovas|Granma|20.36014|-77.05698|0
Las Ovas|Granma|20.63181|-76.77691|0
Las Pailas|Granma|20.37897|-76.74618|0
Las Palmas|Granma|20.43898|-76.3308|0
Las Palmitas|Granma|20.57536|-76.55277|0
Las Palmonas|Granma|19.91756|-77.5011|0
Las Peladas|Granma|20.2307|-76.82769|0
Las Pitas|Granma|20.23307|-76.76941|0
Las Piñas|Granma|20.13643|-76.48806|0
Las Puercas|Granma|19.88333|-77.40675|0
Las Pulsianas|Granma|20.48632|-76.50023|0
Las Tamaras|Granma|20.34503|-76.56405|0
Las Toronjas|Granma|20.16372|-76.46954|0
Las Trochas|Granma|20.01829|-77.26387|0
Las Vegas de Jibacoa|Granma|20.02595|-76.97006|0
Las Villas|Granma|20.46667|-76.36667|0
Leonero|Granma|20.68333|-77.06667|0
Leonero|Granma|20.43747|-77.0344|0
Liberación|Granma|20.14232|-76.99661|0
Lidia Doce|Granma|20.16944|-76.70953|0
Limonar|Granma|20.21667|-76.75|0
Limoncito de Purial|Granma|19.96038|-77.28586|0
Limones|Granma|19.97782|-77.52131|0
Limones|Granma|20.30006|-76.90495|0
Limones|Granma|20.15299|-76.731|0
Limones Abajo|Granma|20.11936|-77.11655|0
Limones Abajo|Granma|20.11935|-77.11653|0
Limones de Caracas|Granma|19.98214|-77.04218|0
Limones de Mota|Granma|19.948|-77.09438|0
Llanos de Mabay|Granma|20.17107|-76.6517|0
Loma Alta|Granma|20.2853|-76.44116|0
Loma Quemada|Granma|20.05203|-77.25342|0
Loma de Piedra|Granma|20.28021|-76.55233|0
Loma del Burro|Granma|20.15363|-76.64623|0
Loma del Yarey|Granma|20.3701|-76.36488|0
Lorenzo Díaz|Granma|20.03818|-77.22188|0
Los Almacenes|Granma|20.18333|-76.76667|0
Los Cayos|Granma|20.30963|-76.83194|0
Los Cayos|Granma|20.59628|-76.73809|0
Los Copales|Granma|20.23403|-76.78946|0
Los Corales|Granma|19.93523|-77.06371|0
Los Corojos|Granma|20.5529|-76.42335|0
Los Corrales|Granma|19.95777|-77.31766|0
Los Espejos|Granma|20.21667|-76.56667|0
Los Guayitos|Granma|20.6022|-76.84072|0
Los Guayitos|Granma|20.6022|-76.8408|0
Los Guayos|Granma|20.14014|-77.39358|0
Los Gómez|Granma|20.36019|-76.41477|0
Los Güiros|Granma|20.42698|-76.97857|0
Los Haticos|Granma|20.5689|-76.52724|0
Los Horneros|Granma|20.17014|-76.51405|0
Los Indios|Granma|20.31478|-76.57451|0
Los Isleños|Granma|20.05413|-76.9808|0
Los Jobos|Granma|20.46667|-76.46667|0
Los Lajales Dos|Granma|20.10721|-76.84758|0
Los Laneros|Granma|20.21165|-76.6274|0
Los Lazos|Granma|20.2|-76.41667|0
Los Lazos|Granma|19.96995|-77.21114|0
Los Letreros|Granma|20.2655|-77.15245|0
Los Lirios Abajo|Granma|20.08016|-76.45294|0
Los Lirios de Naguas|Granma|20.10375|-76.83847|0
Los Llanos|Granma|20.21089|-76.55503|0
Los Mameyes|Granma|20.27825|-76.56243|0
Los Manantiales|Granma|20.26729|-76.72718|0
Los Monos Abajo|Granma|20.13857|-76.42444|0
Los Monos Arriba|Granma|20.12949|-76.4186|0
Los Negritos|Granma|20.07578|-76.81797|0
Los Negros|Granma|20.36667|-77.05|0
Los Negros|Granma|19.97727|-77.22209|0
Los Patos|Granma|20.1|-77.35|0
Los Pedazos|Granma|20.30561|-76.81651|0
Los Pinales|Granma|20.16998|-76.87883|0
Los Puercos|Granma|20.36667|-76.7|0
Los Puercos|Granma|20.23333|-77.05|0
Los Pérez|Granma|20.2365|-76.95099|0
Los Ranchos|Granma|20.28173|-76.769|0
Los Saos|Granma|20.2|-76.5|0
Los Tibes|Granma|20.09415|-77.15993|0
Los Toros|Granma|20.37359|-76.93698|0
Los Trozos|Granma|20.02534|-77.56669|0
Luango|Granma|20.73333|-77.0|0
Mabay|Granma|20.26667|-76.66667|0
Mabay|Granma|20.34495|-76.78231|0
Macaca|Granma|20.08333|-77.46667|0
Macanacú|Granma|20.2008|-76.61805|0
Macuto|Granma|20.30697|-76.87309|0
Macuto Uno|Granma|20.31113|-76.88727|0
Macío|Granma|20.2|-76.85|0
Madre Vieja|Granma|20.20338|-76.95122|0
Madre Vieja|Granma|20.08333|-76.93333|0
Maguanos|Granma|20.67341|-76.59799|0
Maguar|Granma|20.20098|-76.67723|0
Maguaro Abajo|Granma|20.17091|-76.68708|0
Magüeyes|Granma|20.28333|-76.76667|0
Majagualón|Granma|20.21988|-76.4918|0
Mala Noche|Granma|20.4|-77.01667|0
Malacó|Granma|20.40726|-76.87149|0
Malanga|Granma|20.08333|-77.06667|0
Maldita Sea|Granma|20.06591|-76.57906|0
Malvango|Granma|20.36755|-76.71612|0
Mameycito|Granma|19.9352|-77.50245|0
Manaca Abajo|Granma|20.05612|-77.36582|0
Manaca Arriba|Granma|20.05251|-77.35479|0
Manacal|Granma|20.11667|-77.45|0
Manacal|Granma|20.0502|-77.33972|0
Manacal|Granma|19.98074|-77.20293|0
Manacal|Granma|20.17108|-76.62321|0
Manacal Abajo|Granma|20.16507|-76.91825|0
Manajuana|Granma|20.59094|-77.05577|0
Manguito|Granma|20.13333|-77.41667|0
Manguito Viejo|Granma|20.03029|-77.42975|0
Manuel Fajardo|Granma|20.61376|-76.95491|0
Manzanillo|Granma|20.3424|-77.11928|128188
Manáguano|Granma|20.06694|-77.54389|0
Marcano|Granma|20.01758|-77.29716|0
Marcial Jiménez|Granma|20.23673|-77.26441|0
Marea La Luz|Granma|19.91994|-77.20393|0
Marea de Belic|Granma|19.96817|-77.63774|0
Marea de Limones|Granma|19.9747|-77.62274|0
Marea del Portillo|Granma|19.91761|-77.18393|0
Mareón|Granma|19.94242|-77.36094|0
María|Granma|20.06667|-76.61667|0
María Buena|Granma|20.23725|-76.77768|0
María Luisa|Granma|20.3304|-76.77582|0
María Teresa|Granma|20.16667|-76.4|0
Mata Caballo|Granma|20.11475|-77.43583|0
Mateo Romás|Granma|20.19458|-76.98342|0
Media Luna|Granma|20.14211|-77.43594|16713
Mediasito|Granma|20.23333|-76.66667|0
Melones|Granma|20.53577|-76.862|0
Meléndez|Granma|20.38333|-76.53333|0
Meriño|Granma|19.97344|-76.97221|0
Miguel Sánchez|Granma|20.01526|-77.14968|0
Mije Hueco|Granma|20.41787|-76.36611|0
Mijial|Granma|20.366|-76.8506|0
Minas Sun|Granma|20.17444|-76.75722|0
Minas de Frío|Granma|20.00024|-76.98739|0
Mira Flores|Granma|20.31347|-77.05778|0
Miradero|Granma|20.55501|-76.80868|0
Miramar|Granma|19.98389|-77.51178|0
Mogote|Granma|20.20103|-76.67805|0
Molino Rojo|Granma|20.43372|-76.64661|0
Molino de Piedra|Granma|20.12869|-76.94019|0
Mompié|Granma|20.00129|-76.94305|0
Monjará|Granma|20.2795|-76.59564|0
Monte Adentro|Granma|20.3878|-76.85767|0
Monte Alto|Granma|20.33051|-77.07996|0
Monte Alto|Granma|20.39839|-76.39633|0
Monte Carlos|Granma|20.30379|-76.80286|0
Monte Gordo|Granma|19.88805|-77.70655|0
Monte Oscuro|Granma|20.29551|-76.57876|0
Monte Oscuro|Granma|20.39915|-76.9091|0
Monterito|Granma|20.05454|-77.49104|0
Montero|Granma|20.04777|-77.49781|0
Montero|Granma|20.16509|-76.76435|0
Montes Verdes|Granma|20.391|-76.60103|0
Mota|Granma|19.91127|-77.15486|0
Mota Dos|Granma|19.90942|-77.14193|0
Mota Uno|Granma|19.91368|-77.1583|0
Muela Quieta|Granma|20.06111|-77.28656|0
Mártires de Artemisa|Granma|20.43409|-76.52774|0
Mártires de Artemisa|Granma|20.55|-76.49056|0
Médano de Cauto|Granma|20.55|-77.25|0
Naranjo|Granma|20.08333|-77.26667|0
Naranjo|Granma|20.51028|-76.55111|0
Nave del Dátil|Granma|20.30878|-76.63852|0
Niquerito|Granma|20.05|-77.46667|0
Niquero|Granma|20.04592|-77.58042|18771
Nistal|Granma|20.08333|-76.55|0
Nogueíro|Granma|20.20101|-77.21027|0
Novillas Adentro|Granma|20.34102|-77.02518|0
Nueva|Granma|20.18333|-77.35|0
Nuevo Mundo|Granma|19.87338|-77.43125|0
Nuevo Yao|Granma|20.18592|-76.71264|0
Ojo de Agua|Granma|20.29475|-76.55076|0
Ojo de Agua|Granma|20.11667|-77.46667|0
Ojo de Agua|Granma|19.92043|-77.60412|0
Ojo de Agua Arriba|Granma|19.95537|-77.38319|0
Ojo de Agua de Campechuela|Granma|20.22375|-77.25362|0
Ojo de Toro|Granma|19.88316|-77.4542|0
Omar Rivero|Granma|20.32616|-77.06249|0
Ortega|Granma|20.1|-77.33333|0
Ortega|Granma|20.21818|-76.46269|0
Ovejuela|Granma|20.54105|-76.97792|0
Pablo Arriba|Granma|20.01459|-77.41711|0
Pablo Bejuquero|Granma|20.02941|-77.27447|0
Palacios Dos|Granma|20.12604|-77.24116|0
Palasi|Granma|20.40456|-76.45603|0
Palizón|Granma|20.05519|-77.56634|0
Palma Criolla|Granma|20.07874|-76.90017|0
Palma de La Cruz|Granma|19.94634|-77.66397|0
Palma del Perro|Granma|20.19766|-76.42305|0
Palmar|Granma|19.96667|-77.46667|0
Palmar|Granma|20.35028|-77.0925|0
Palmarito|Granma|20.20175|-77.28837|0
Palmarito|Granma|20.26028|-76.79257|0
Palmarito|Granma|20.45719|-76.39937|0
Palmarito Abajo|Granma|20.21535|-77.04722|0
Palmarito Arriba|Granma|20.20258|-77.03603|0
Palmarón|Granma|20.31711|-76.43512|0
Palmas Altas|Granma|20.3|-77.06667|0
Palmas Altas|Granma|20.33061|-77.06829|0
Palo Quemado|Granma|20.10513|-77.23397|0
Palo Seco|Granma|20.41623|-77.02559|0
Paloma|Granma|20.2|-76.86667|0
Panamá|Granma|20.0572|-77.12191|0
Papi Lastre|Granma|20.51345|-76.47251|0
Paquito Rosales|Granma|20.14769|-77.09224|0
Paquito Rosales|Granma|20.29209|-76.83909|0
Pardo|Granma|20.02836|-77.19017|0
Paso Estancia|Granma|20.57417|-76.75417|0
Paso Malo|Granma|20.13514|-76.94747|0
Paso Viejo|Granma|20.55128|-76.47943|0
Paso de Lajas|Granma|19.96183|-77.24152|0
Paso la Caridad|Granma|20.13333|-77.18333|0
Pastora|Granma|20.53333|-76.85|0
Pata La Mesa|Granma|20.02657|-76.71392|0
Patricio|Granma|19.95708|-77.16372|0
Pedregales|Granma|20.25042|-76.67313|0
Pedro Guerrero|Granma|20.53937|-76.85302|0
Peladeros Abajo|Granma|20.10502|-76.93354|0
Peralejo|Granma|20.28641|-76.73299|0
Peralejo|Granma|20.19259|-76.94132|0
Perico|Granma|19.97737|-77.22222|0
Pestán|Granma|20.55267|-76.44163|0
Peña Arriba|Granma|20.14869|-76.62755|0
Piloncito|Granma|19.98388|-77.44625|0
Pilón|Granma|19.90553|-77.32152|28752
Pimental|Granma|20.02576|-77.4106|0
Pinalito|Granma|20.14031|-76.50235|0
Pinalito|Granma|20.33726|-76.57799|0
Pinar Quemado|Granma|20.10003|-76.73083|0
Pinar Quemado Arriba|Granma|20.07677|-76.73191|0
Pinar de Morales|Granma|20.18406|-76.60128|0
Pino del Agua Arriba|Granma|20.06644|-76.6062|0
Piñonal|Granma|20.01555|-77.04923|0
Planta Asfalto|Granma|20.14992|-76.94556|0
Platanito|Granma|20.10046|-76.75769|0
Playa Hicacos|Granma|19.87562|-77.32006|0
Playas Coloradas|Granma|19.9|-77.71667|0
Pollán|Granma|20.25|-76.95|0
Polo Norte|Granma|20.01159|-76.99868|0
Polvorín|Granma|20.06667|-76.95|0
Pompita|Granma|20.34186|-76.70557|0
Pompita|Granma|20.33333|-76.7|0
Pons|Granma|20.02433|-77.35762|0
Portada de la Libertad|Granma|19.91388|-77.69736|0
Pozo Blanco|Granma|19.92595|-77.46083|0
Pozo Cuadrado|Granma|20.38956|-76.69229|0
Pozo Empalao|Granma|19.89078|-77.47632|0
Pozo Frío|Granma|20.18517|-76.50217|0
Pozo Hondo|Granma|19.96667|-77.05|0
Pozo Redondo|Granma|19.9765|-77.48815|0
Pozo Redondo|Granma|20.60795|-76.57427|0
Presilla|Granma|20.25|-76.81667|0
Providencia|Granma|20.08453|-76.92983|0
Puchara|Granma|20.61669|-76.71165|0
Pueblo Nuevo|Granma|20.1844|-76.51872|0
Pueblo Nuevo|Granma|20.66674|-76.62968|0
Pueblo Nuevo|Granma|20.24356|-76.69289|0
Pueblo Nuevo|Granma|20.49338|-76.4354|0
Pueblo Nuevo|Granma|20.31149|-76.84525|0
Pueblo Nuevo|Granma|20.15492|-76.78827|0
Puente de Guillén|Granma|20.70212|-76.99809|0
Puente de Yao|Granma|20.26156|-76.76221|0
Puercas Gordas|Granma|20.09884|-77.05976|0
Puerto Viejo|Granma|20.13333|-77.43333|0
Punta Alegre|Granma|20.11667|-76.75|0
Punta Alegre|Granma|20.0843|-77.31726|0
Punta Isleña|Granma|20.22769|-76.95035|0
Punta de Cana|Granma|20.22106|-76.813|0
Punta de Humo|Granma|20.2|-77.23333|0
Punta de Jagua|Granma|20.25745|-76.69954|0
Punta de Piedra|Granma|19.90972|-77.24526|0
Punta de Piedra|Granma|20.25447|-77.20657|0
Punto Nuevo|Granma|20.03764|-77.36642|0
Punto Nuevo|Granma|20.12771|-76.9802|0
Punto Nuevo|Granma|20.19091|-77.32866|0
Purial de Jibacoa|Granma|20.13333|-77.05|0
Que Veo|Granma|20.18823|-76.42036|0
Quemado|Granma|20.65|-76.8|0
Quemado|Granma|20.63333|-76.76667|0
Rafael González|Granma|20.32961|-77.06188|0
Ramírez|Granma|20.13726|-76.6852|0
Ramón del Portillo|Granma|19.95826|-77.25289|0
Rancho Claro|Granma|20.0877|-76.8396|0
Rancho Grande|Granma|19.95463|-76.98665|0
Rancho Viejo Abajo|Granma|20.01955|-77.43549|0
Rancho Viejo Arriba|Granma|19.99554|-77.42662|0
Rancho de Guá|Granma|20.01805|-77.11158|0
Rangel|Granma|20.52572|-76.71533|0
Ravelo|Granma|20.30282|-76.85762|0
Regal|Granma|20.11445|-77.10386|0
Reparto Nuevo Bayamo|Granma|20.36667|-76.63333|0
Reparto Reynaldo Gutiérrez|Granma|20.27838|-76.71921|0
Repelón|Granma|20.30608|-76.88131|0
Revacadero|Granma|20.06789|-77.37898|0
Reventón|Granma|19.88333|-77.36667|0
Reytor|Granma|19.98662|-77.11608|0
Rincón Dos|Granma|20.15507|-77.18503|0
Rincón Tres|Granma|19.86631|-77.35347|0
Rincón de Limones|Granma|20.12652|-77.11612|0
Rivero|Granma|20.29925|-76.86212|0
Roja|Granma|20.49917|-76.82444|0
Ronogosa|Granma|20.31667|-76.91667|0
Rosabal|Granma|20.3|-77.13333|0
Rovira|Granma|20.31667|-76.98333|0
Río Cauto|Granma|20.55981|-76.91665|23737
Río Nuevo|Granma|19.92332|-77.55594|0
Río de Guisa|Granma|20.22777|-76.55356|0
Sabana Larga|Granma|20.17355|-76.92127|0""",
        """Sabana Nueva|Granma|20.36508|-77.03208|0
Sabana Nueva|Granma|20.40185|-76.76376|0
Sabanas Nuevas|Granma|20.41014|-76.97502|0
Sabanilla|Granma|20.28867|-76.79485|0
Sabanilla|Granma|20.28333|-76.78333|0
Sabanilla Norte|Granma|20.51881|-76.27142|0
Saborit|Granma|20.06667|-77.33333|0
Sabánilla|Granma|20.19825|-77.15834|0
Sacristía|Granma|19.99278|-77.48608|0
Sainicú|Granma|20.25332|-76.76512|0
Sajonao|Granma|20.15649|-77.42649|0
Saladillo|Granma|20.65|-76.78333|0
Salado|Granma|20.33333|-77.08333|0
Saltadero|Granma|20.13852|-76.5713|0
Salto Chiquito|Granma|20.19227|-76.62779|0
Salto del Rayo|Granma|20.07671|-77.13813|0
San Agustín|Granma|20.42604|-76.66902|0
San Agustín|Granma|20.05|-77.4|0
San Agustín|Granma|19.96185|-77.55669|0
San Andrés|Granma|20.25|-76.56667|0
San Antonio|Granma|20.52359|-76.5642|0
San Antonio|Granma|20.23333|-76.81667|0
San Antonio|Granma|20.18298|-76.7761|0
San Antonio|Granma|20.46667|-76.93333|0
San Antonio|Granma|20.31667|-76.66667|0
San Antonio|Granma|20.25281|-77.1849|0
San Antonio|Granma|20.22571|-77.27433|0
San Antonio|Granma|19.91377|-77.3802|0
San Antonio|Granma|20.3232|-77.07297|0
San Antonio de Baja|Granma|20.19895|-76.89747|0
San Antonio de Jó|Granma|20.1323|-77.28435|0
San Apapusio|Granma|20.24434|-76.73123|0
San Carlos|Granma|20.2|-77.28333|0
San Carlos|Granma|20.02585|-77.3089|0
San Diego|Granma|20.11451|-77.46222|0
San Esteban|Granma|20.36173|-76.6961|0
San Felipe|Granma|20.19289|-76.79168|0
San Felipe|Granma|20.40762|-76.77719|0
San Fernando|Granma|20.35721|-77.05816|0
San Francisco|Granma|20.21667|-77.35|0
San Francisco|Granma|20.28111|-77.12971|0
San Francisco|Granma|20.3975|-77.00662|0
San Francisco|Granma|20.35852|-76.50193|0
San Francisco|Granma|20.08754|-77.47011|0
San Francisco de Cuchillo|Granma|20.08444|-77.50861|0
San Ignacio|Granma|20.14273|-76.6096|0
San Joaquín|Granma|20.51667|-76.78333|0
San Joaquín|Granma|20.31667|-77.11667|0
San Joaquín|Granma|20.1|-77.26667|0
San Joaquín de la Güira|Granma|20.55|-76.88333|0
San José|Granma|20.4|-76.76667|0
San José|Granma|20.3|-77.15|0
San José|Granma|20.23264|-76.59073|0
San José|Granma|20.21667|-77.18333|0
San José|Granma|20.11399|-77.30656|0
San José de Cautillo|Granma|20.39578|-76.54077|0
San José de Yao|Granma|20.14535|-76.70457|0
San José de las Peladas|Granma|20.24559|-76.82182|0
San José del Retiro|Granma|20.36667|-76.45|0
San Juan|Granma|20.43993|-76.238|0
San Juan Dos Abajo|Granma|20.17848|-76.90065|0
San Juan Dos Arriba|Granma|20.16867|-76.89384|0
San Juan Uno|Granma|20.17781|-76.90978|0
San Juan de Buenavista|Granma|20.16667|-76.78333|0
San Lorenzo|Granma|20.26667|-76.7|0
San Lorenzo|Granma|20.28886|-76.60066|0
San Lorenzo|Granma|20.01525|-77.02127|0
San Lucas|Granma|20.25065|-76.94034|0
San Manuel|Granma|20.31667|-76.9|0
San Marcial|Granma|20.25|-76.96667|0
San Mateo|Granma|20.60747|-76.97168|0
San Miguel|Granma|20.23333|-76.95|0
San Miguel|Granma|20.14143|-76.75144|0
San Nicolás|Granma|19.98828|-77.32068|0
San Pablo de Yao|Granma|20.14823|-76.7009|0
San Pablo de Yao Abajo|Granma|20.16667|-76.7|0
San Pedro|Granma|20.2998|-76.60932|0
San Rafael|Granma|20.58333|-76.88333|0
San Rafael|Granma|20.38351|-76.5851|0
San Rafael|Granma|20.38902|-76.76718|0
San Ramón|Granma|20.2087|-77.36111|0
San Ramón del Jagüey|Granma|20.34718|-76.52506|0
San Silvestre|Granma|20.53667|-76.70361|0
San Vicente|Granma|20.23333|-76.8|0
San Vicente|Granma|20.14874|-77.03904|0
San Vicente|Granma|20.09219|-77.20201|0
Santa Ana|Granma|20.46667|-76.5|0
Santa Ana de Naguas|Granma|20.13138|-76.90173|0
Santa Bárbara|Granma|20.25747|-76.59062|0
Santa Bárbara|Granma|20.21667|-76.56667|0
Santa Bárbara|Granma|19.90079|-77.54495|0
Santa Bárbara|Granma|20.73502|-77.16745|0
Santa Cruz|Granma|20.45408|-76.42385|0
Santa Elena|Granma|20.31667|-77.1|0
Santa Elena|Granma|20.08841|-77.1844|0
Santa Flora|Granma|20.1|-77.43333|0
Santa Gertrudis|Granma|20.41667|-76.9|0
Santa Gertrudis|Granma|20.41772|-76.5601|0
Santa Inés|Granma|19.98333|-77.03333|0
Santa Isabel|Granma|20.33333|-77.11667|0
Santa Isabel|Granma|20.04824|-77.50387|0
Santa Isabel|Granma|20.35971|-76.67527|0
Santa Martha|Granma|20.03549|-77.53725|0
Santa María|Granma|20.09023|-77.3957|0
Santa María|Granma|20.13333|-76.38333|0
Santa María|Granma|20.08333|-77.03333|0
Santa María|Granma|20.41668|-76.59379|0
Santa María|Granma|20.37573|-77.02779|0
Santa María|Granma|20.03822|-77.13403|0
Santa María|Granma|20.37509|-77.0275|0
Santa María|Granma|19.96327|-77.48164|0
Santa María de las Mangas|Granma|20.44406|-76.67885|0
Santa Mónica|Granma|20.49806|-76.54806|0
Santa Rita|Granma|20.32789|-76.91369|0
Santa Rita|Granma|20.33247|-76.48213|0
Santa Rita|Granma|20.13357|-77.38755|0
Santa Rosa|Granma|20.55|-76.91667|0
Santa Rosa|Granma|20.15124|-76.74973|0
Santa Rosa Siete|Granma|20.60694|-76.85889|0
Santa Rosa de Ceiba Hueca|Granma|20.19722|-77.30305|0
Santa Teresa|Granma|20.33333|-76.9|0
Santa Teresa|Granma|20.41667|-76.55|0
Santa Úrsula|Granma|20.47306|-76.27846|0
Santa Úrsula|Granma|20.12126|-76.41248|0
Santana Arriba|Granma|20.016|-76.86891|0
Santo Domingo|Granma|20.04216|-76.90351|0
Sao Abajo|Granma|20.53528|-76.56722|0
Sao Grande|Granma|20.10104|-77.00221|0
Sao del Coco|Granma|20.33222|-76.57036|0
Saramaguallón|Granma|20.3914|-76.91462|0
Saturnino|Granma|19.92023|-77.2956|0
Seca Abajo|Granma|20.47629|-76.38394|0
Seca Arriba|Granma|20.46591|-76.37616|0
Secadero|Granma|20.21583|-77.13139|0
Sedano|Granma|20.3|-76.88333|0
Severiana|Granma|20.1591|-76.74309|0
Sevilla Abajo|Granma|20.072|-77.5333|0
Sevilla Arriba|Granma|19.96735|-77.42042|0
Sibama|Granma|20.11801|-77.36684|0
Sierra Maestra|Granma|20.10403|-76.99095|0
Siete Palmas|Granma|20.40195|-76.77057|0
Siete Piezas|Granma|19.94899|-77.65252|0
Siguanea|Granma|19.90242|-77.36711|0
Silantros|Granma|19.97285|-77.18459|0
Sitio de Jíbaro|Granma|20.06702|-77.32067|0
Sofía|Granma|20.31434|-76.94448|0
Soledad|Granma|20.38311|-76.74523|0
Soledad|Granma|19.97599|-77.58577|0
Soledad|Granma|19.96667|-77.41667|0
Soledad Dos|Granma|20.24539|-77.12641|0
Solís|Granma|20.28908|-76.70413|0
Success|Granma|20.15|-76.7|0
Sucesores de Casas|Granma|20.05|-76.98333|0
Surí|Granma|20.54312|-76.81479|0
Tamarindo|Granma|20.11034|-77.17613|0
Tamarindo Centro|Granma|20.3763|-76.58386|0
Tamarindo Oeste|Granma|20.37194|-76.57216|0
Tana|Granma|20.1215|-77.31912|0
Tana|Granma|20.11667|-77.33333|0
Tasajera|Granma|20.62309|-76.68111|0
Tasajera|Granma|20.46057|-76.38442|0
Tasajeras|Granma|20.58333|-76.69944|0
Tasajeras Dos|Granma|20.62384|-76.68149|0
Tejar|Granma|20.35|-77.08333|0
Tejas|Granma|20.33333|-76.46667|0
Tiburcio|Granma|19.91338|-77.26892|0
Tierra Negra|Granma|20.27079|-76.73092|0
Tiguabo|Granma|20.56901|-76.77459|0
Tira Palos|Granma|20.38554|-76.72457|0
Tranquera|Granma|20.62063|-76.59753|0
Tres Macios|Granma|20.42217|-76.72879|0
Tres Macíos|Granma|20.42251|-76.72944|0
Troya|Granma|20.26806|-77.20833|0
Trozo Solo|Granma|20.1312|-76.47938|0
Tuabeque|Granma|20.28874|-76.75808|0
Turcios Lima|Granma|20.34533|-76.51419|0
Tínima|Granma|20.26667|-76.8|0
Unidad Nueve|Granma|20.13389|-77.00501|0
Urquiza|Granma|20.34095|-76.5058|0
Vacajama|Granma|20.34401|-76.69013|0
Vado del Yeso|Granma|20.66749|-76.88531|0
Valenzuela|Granma|20.22734|-76.724|0
Vareón|Granma|19.89505|-77.70415|0
Vega Grande|Granma|20.20307|-76.52245|0
Vega Grande|Granma|20.11057|-76.67336|0
Vega Larga|Granma|20.23835|-76.96341|0
Vegueta Larga|Granma|20.16291|-76.54701|0
Veguita|Granma|20.31243|-76.90501|0
Veintiséis de Julio|Granma|20.28485|-77.13964|0
Veintiséis de Julio|Granma|20.43297|-76.5265|0
Venecia|Granma|20.2|-77.2|0
Venecia|Granma|20.35619|-77.07057|0
Vereda|Granma|19.91501|-77.08356|0
Vicana|Granma|20.29687|-76.78508|0
Vicana Abajo|Granma|20.11852|-77.4217|0
Vicana Arriba|Granma|19.9957|-77.37945|0
Vicana Arriba|Granma|19.9946|-77.37899|0
Vicentillo|Granma|20.55824|-76.73507|0
Victoria Abajo|Granma|20.02227|-77.48679|0
Victoria Arriba|Granma|20.00227|-77.48182|0
Victorino|Granma|20.14769|-76.43444|0
Villa Blanca|Granma|20.31667|-77.13333|0
Villa Blanca|Granma|20.16494|-76.76006|0
Virey|Granma|20.26667|-76.73333|0
Virrey|Granma|20.21364|-76.6721|0
Vivian|Granma|20.65306|-76.55972|0
William Soler|Granma|20.28633|-76.68457|0
Yaguanabo|Granma|20.60992|-76.77097|0
Yamagual|Granma|20.31667|-76.93333|0
Yao Centro|Granma|20.17271|-76.70519|0
Yao Nave|Granma|20.16111|-76.69792|0
Yao Vivero|Granma|20.14334|-76.70111|0
Yara|Granma|20.27417|-76.95227|28944
Yara Arriba|Granma|20.22446|-76.9646|0
Yaragabo|Granma|20.09955|-77.42606|0
Yaragabo|Granma|20.08333|-77.41667|0
Yucayo|Granma|20.47875|-76.8119|0
Yuraguana|Granma|19.97711|-77.56217|0
Yuraguanal|Granma|20.60952|-76.79578|0
Zamora|Granma|20.60722|-76.74639|0
Zarzal|Granma|20.19012|-76.9526|0
Zona de Calicito|Granma|20.25|-77.18333|0
Águila|Granma|20.08333|-77.25|0
Achotal|Guantánamo|20.39083|-75.33269|0
Agapito|Guantánamo|20.23333|-75.41667|0
Aguacatal|Guantánamo|20.16084|-74.38774|0
Aguacate Arriba|Guantánamo|20.39466|-75.26279|0
Aguadillas Abajo|Guantánamo|20.31861|-74.445|0
Aguanta|Guantánamo|20.28333|-74.45|0
Alcalá|Guantánamo|20.17256|-74.22041|0
Alegría Chiquita|Guantánamo|20.31289|-74.86122|0
Alto de Cotilla|Guantánamo|20.17044|-74.48518|0
Alto de Fulón|Guantánamo|20.30543|-74.2454|0
Alto de Tío Pancho|Guantánamo|20.13397|-74.595|0
Alto de la Farola|Guantánamo|20.15778|-74.49056|0
Alto de la Lechuza|Guantánamo|20.45955|-74.58112|0
Alto del Cedro|Guantánamo|20.12304|-74.43988|0
Alto del Dejao|Guantánamo|20.34158|-75.38686|0
Alto del Mango|Guantánamo|20.30706|-75.14699|0
Alto del Quimbuelo|Guantánamo|20.20347|-74.80808|0
Arenal|Guantánamo|20.31839|-74.89197|0
Arenal|Guantánamo|20.43329|-75.1731|0
Argeo Martínez|Guantánamo|20.20399|-75.17676|0
Arroyo Blanco|Guantánamo|20.32448|-74.62469|0
Arroyo Blanco|Guantánamo|20.23111|-74.9925|0
Arroyo Blanco|Guantánamo|20.4|-75.23333|0
Arroyo Blanco|Guantánamo|20.13471|-74.42948|0
Arroyo Bueno|Guantánamo|20.32648|-74.90516|0
Arroyo Dos|Guantánamo|20.21194|-74.36444|0
Arroyo Frío|Guantánamo|20.17721|-74.56945|0
Arroyo Frío|Guantánamo|20.27691|-74.83263|0
Arroyo Grande|Guantánamo|20.11944|-74.46944|0
Arroyo Hondo|Guantánamo|20.23842|-75.14855|0
Arroyo Hondo|Guantánamo|20.10617|-75.12691|0
Arroyo Hondo|Guantánamo|20.15056|-74.60278|0
Arroyo La Vaca|Guantánamo|20.1314|-74.35237|0
Arroyo Negro|Guantánamo|20.08278|-75.42417|0
Arroyo Seco|Guantánamo|20.11528|-74.29083|0
Arroyo Uno|Guantánamo|20.22111|-74.36917|0
Arroyo de Jojo|Guantánamo|20.12176|-74.55949|0
Arroyo del Medio|Guantánamo|20.35097|-74.93333|0
Arroyo del Perro|Guantánamo|20.30519|-74.55822|0
Arroyón|Guantánamo|20.07194|-74.45222|0
Augusto Sandino|Guantánamo|20.41484|-74.93952|0
Avispero|Guantánamo|20.35|-75.13333|0
Babiney Colorado|Guantánamo|20.24361|-75.24556|0
Baire|Guantánamo|20.18333|-75.43333|0
Baitiquirí|Guantánamo|20.03359|-74.86444|0
Baldor|Guantánamo|20.34792|-75.0313|0
Banito Cuatro|Guantánamo|20.25363|-75.31342|0
Banito Seis|Guantánamo|20.24917|-75.32487|0
Baracoa|Guantánamo|20.34801|-74.49714|48362
Bariguá|Guantánamo|20.29506|-74.34049|0
Barigüita|Guantánamo|20.29303|-74.3232|0
Barlovento|Guantánamo|20.02639|-74.85139|0
Barrancadero|Guantánamo|20.28277|-74.38912|0
Batey Durano|Guantánamo|20.37806|-74.91333|0
Bayate|Guantánamo|20.33432|-75.36528|0
Bayate|Guantánamo|20.33793|-75.36621|0
Bejuquera|Guantánamo|19.98892|-75.40746|0
Bella Vista|Guantánamo|20.23528|-75.46617|0
Belona|Guantánamo|20.18337|-75.45897|0
Bermejal|Guantánamo|20.32605|-74.4873|0
Bernardo|Guantánamo|20.36375|-74.60407|0
Bernardo|Guantánamo|20.32215|-74.86582|0
Bernardo de Tacajó|Guantánamo|20.36337|-74.63278|0
Blanquizal|Guantánamo|20.27204|-75.09677|0
Boca de Jaguaní|Guantánamo|20.37976|-74.69635|0
Boca de Jauco|Guantánamo|20.0799|-74.3425|0
Boca de Miel|Guantánamo|20.33602|-74.4715|0
Boca de Naranjo|Guantánamo|20.37167|-74.64874|0
Boca de Quibiján|Guantánamo|20.35528|-74.63944|0
Boca de Yumurí|Guantánamo|20.3|-74.29807|0
Boca del Dajao|Guantánamo|20.21434|-74.89784|0
Boca del Pinar|Guantánamo|20.43439|-75.15631|0
Boma|Guantánamo|20.30622|-74.4081|0
Boma|Guantánamo|20.31083|-74.41556|0
Bombí|Guantánamo|20.3743|-75.38981|0
Bombín|Guantánamo|20.37333|-75.39472|0
Boquerón|Guantánamo|20.27821|-75.07176|0
Boruga|Guantánamo|20.30139|-74.29833|0
Brazo Seco|Guantánamo|20.00528|-75.39316|0
Buena Ventura|Guantánamo|20.34224|-75.44478|0
Buena Vista|Guantánamo|20.37265|-74.9791|0
Buenavista|Guantánamo|20.24996|-74.35311|0
Báez|Guantánamo|20.44977|-74.58073|0
Cabacu|Guantánamo|20.32126|-74.47933|0
Cabacú|Guantánamo|20.32361|-74.47667|0
Cabeza de Vaca|Guantánamo|20.25859|-74.83799|0
Cabezada|Guantánamo|20.06139|-74.98393|0
Caguairan Blanco|Guantánamo|20.14583|-75.27889|0
Cagüeyba|Guantánamo|20.12302|-74.34885|0
Cagüeybaje|Guantánamo|20.21119|-74.45695|0
Cagüinas|Guantánamo|20.30589|-74.44007|0
Caimanera|Guantánamo|19.99052|-75.15179|0
Cajobabo|Guantánamo|20.0741|-74.49603|0
Cajobabo|Guantánamo|20.07288|-74.49569|0
Caleta|Guantánamo|20.11144|-74.30695|0
Camarones|Guantánamo|20.44501|-74.59776|0
Campo Largo|Guantánamo|20.43333|-75.33333|0
Canabacoa|Guantánamo|20.13448|-75.35476|0
Cane|Guantánamo|20.411|-74.54135|0
Cantarrana|Guantánamo|20.21126|-74.40399|0
Cantillo|Guantánamo|20.13805|-74.26974|0
Capiro|Guantánamo|20.21973|-74.3932|0
Carbonera|Guantánamo|20.53061|-74.70119|0
Cardonal|Guantánamo|20.06575|-74.78557|0
Carolina|Guantánamo|20.34111|-74.98306|0
Carrera Larga|Guantánamo|20.2403|-75.31619|0
Carrión|Guantánamo|20.15628|-74.5922|0
Cascajal|Guantánamo|20.14627|-74.82067|0
Casimba|Guantánamo|20.02263|-75.44756|0
Casimba Abajo|Guantánamo|20.22541|-75.1265|0
Casimba Arriba|Guantánamo|20.25256|-75.12813|0
Casisey Abajo|Guantánamo|20.15722|-75.1375|0
Casisey Arriba|Guantánamo|20.25256|-75.07419|0
Cataluña|Guantánamo|20.01444|-75.43639|0
Cayamo|Guantánamo|20.01681|-75.22312|0
Cayo Boruco|Guantánamo|20.28804|-74.4214|0
Cayo Güin|Guantánamo|20.43365|-74.56805|0
Cayo Hueso|Guantánamo|20.27306|-74.86778|0
Cayo Verde|Guantánamo|20.1299|-74.29802|0
Cañas|Guantánamo|20.3954|-75.18851|0
Cañas|Guantánamo|20.12667|-74.3375|0
Caño Verga|Guantánamo|20.0002|-75.20607|0
Cedro Arriba|Guantánamo|20.21666|-74.27267|0
Centeno|Guantánamo|20.17527|-74.86719|0
Cerrajón|Guantánamo|20.42738|-75.1523|0
Chafarina|Guantánamo|20.1663|-74.24858|0
Chapala|Guantánamo|20.20712|-75.31244|0
Cidra|Guantánamo|20.3|-75.35|0
Ciro Frías|Guantánamo|20.10296|-75.00466|0
Clemencia|Guantánamo|20.23667|-75.16222|0
Colorado|Guantánamo|20.36564|-75.05371|0
Confluente|Guantánamo|20.16056|-75.1925|0
Consolación|Guantánamo|20.24856|-74.4102|0
Consuelo|Guantánamo|20.25|-75.43333|0
Corcobado|Guantánamo|20.13333|-75.41667|0
Corralillo|Guantánamo|20.21665|-75.44695|0
Costa Rica|Guantánamo|20.17873|-75.42059|0
Cuajimero|Guantánamo|20.13987|-74.36153|0
Cuatro Caminos|Guantánamo|20.18166|-75.18957|0
Cuchillito|Guantánamo|20.24727|-74.37062|0
Cuesta Chivo|Guantánamo|20.25|-74.16667|0
Cuesta Colorada|Guantánamo|20.33889|-74.53694|0
Cueva Arriba|Guantánamo|20.26667|-75.05|0
Cueva Fría|Guantánamo|20.2603|-74.38431|0
Cueva del Agua|Guantánamo|20.25754|-74.16724|0
Cuevita|Guantánamo|20.37139|-74.95167|0
Cumberlán|Guantánamo|19.97676|-75.30694|0
Cuneira|Guantánamo|20.22758|-75.35875|0
Cupeyal|Guantánamo|20.31992|-75.32866|0
Dagamal|Guantánamo|20.36788|-74.94659|0
Diamante|Guantánamo|20.34157|-74.94355|0
Dios Ayuda|Guantánamo|20.31126|-75.03897|0
Domingo Perez|Guantánamo|20.07206|-74.62526|0
Domínguez|Guantánamo|20.36667|-74.95|0
Dos Bocas|Guantánamo|20.30514|-74.48766|0
Dos Bocas|Guantánamo|20.04667|-75.36333|0
Dos Brazos|Guantánamo|20.24241|-74.83609|0
Dos Hermanas|Guantánamo|20.16667|-74.2|0
Dos Pasos|Guantánamo|20.3401|-74.91846|0
Dos Ríos|Guantánamo|20.36938|-74.96629|0
Duaba|Guantánamo|20.38056|-74.5375|0
Duany|Guantánamo|20.17022|-75.40978|0
Díaz|Guantánamo|20.36722|-74.92389|0
Egipto|Guantánamo|20.21831|-75.42656|0
El Acano|Guantánamo|20.24868|-74.90369|0
El Acueducto|Guantánamo|20.01187|-75.03212|0
El Aguacate|Guantánamo|20.15177|-74.59381|0
El Aguacate|Guantánamo|20.37899|-74.67847|0
El Ají|Guantánamo|20.25083|-74.93333|0
El Ají|Guantánamo|20.21278|-75.07667|0
El Almirante|Guantánamo|20.40064|-75.18604|0
El Bagá|Guantánamo|19.98559|-74.91696|0
El Bagá|Guantánamo|20.14972|-74.45139|0
El Bajo|Guantánamo|20.30252|-74.41647|0
El Barreno|Guantánamo|20.32743|-74.68833|0
El Batea|Guantánamo|20.14875|-74.49536|0
El Bejuco|Guantánamo|20.14192|-74.32877|0
El Bejuco|Guantánamo|20.32423|-74.94052|0
El Beril|Guantánamo|20.14924|-74.24138|0
El Blanquillo|Guantánamo|20.28722|-74.47806|0
El Bosque|Guantánamo|20.06444|-75.21472|0
El Canal|Guantánamo|20.07195|-74.61968|0
El Cardonal|Guantánamo|20.09879|-74.62976|0
El Caró|Guantánamo|20.20563|-75.33098|0
El Cayo|Guantánamo|20.19352|-74.26913|0
El Cañito|Guantánamo|20.08421|-74.98816|0
El Cerezo|Guantánamo|20.09311|-74.53004|0
El Cerqueo|Guantánamo|20.22943|-74.55459|0
El Cerro de Capiro|Guantánamo|20.2377|-74.3949|0
El Cerro del Capiro|Guantánamo|20.23722|-74.39306|0
El Chalet|Guantánamo|20.28067|-75.15133|0
El Chibás|Guantánamo|20.01111|-75.39083|0
El Chorrito|Guantánamo|20.22747|-74.43911|0
El Chote|Guantánamo|20.15145|-74.72923|0
El Cilindro|Guantánamo|20.33307|-74.92192|0
El Clueco|Guantánamo|20.34504|-74.90948|0
El Corojito|Guantánamo|20.13192|-74.99801|0
El Corojo|Guantánamo|20.13101|-74.84495|0
El Corojo|Guantánamo|20.13184|-74.99779|0
El Corojo|Guantánamo|20.13322|-74.50244|0
El Crucero|Guantánamo|20.16781|-74.73978|0
El Crucero|Guantánamo|20.17811|-74.78238|0
El Cuatro y Medio|Guantánamo|20.2346|-75.43594|0
El Cuero|Guantánamo|20.22617|-74.8876|0
El Cuero|Guantánamo|20.0219|-75.2282|0
El Cuero|Guantánamo|20.12374|-74.58513|0
El Cupey|Guantánamo|20.19255|-74.25311|0
El Dejao|Guantánamo|20.35004|-75.3998|0
El Descanso|Guantánamo|19.95815|-75.38662|0
El Descanso|Guantánamo|20.14268|-74.49698|0
El Deseo|Guantánamo|20.17167|-75.04222|0
El Diamante|Guantánamo|20.11534|-74.26594|0
El Diferencial|Guantánamo|20.29416|-74.51251|0
El Fotuto|Guantánamo|20.12631|-74.70483|0
El Guagüi|Guantánamo|20.26586|-74.32316|0
El Guamá|Guantánamo|20.30432|-74.47872|0
El Guayabo|Guantánamo|20.27098|-74.4624|0
El Guárano|Guantánamo|20.13327|-74.27005|0
El Güiral Abajo|Guantánamo|20.31271|-75.40344|0
El Güiral Arriba|Guantánamo|20.32367|-75.41857|0
El Güirito|Guantánamo|20.28213|-74.4045|0
El Jardín|Guantánamo|20.36097|-75.23929|0
El Jiqui|Guantánamo|20.12421|-74.53195|0
El Jobal|Guantánamo|20.26635|-74.33782|0
El Jobito|Guantánamo|20.18274|-74.7582|0
El Jobito|Guantánamo|20.18833|-74.54361|0
El Jubo|Guantánamo|20.23399|-74.8072|0
El Junco|Guantánamo|20.36089|-74.64664|0
El Justal|Guantánamo|20.33012|-74.98696|0
El Laurel|Guantánamo|20.26104|-74.46187|0
El Lechero|Guantánamo|20.30402|-74.98401|0
El Lirial|Guantánamo|20.39167|-74.93833|0
El Lirial|Guantánamo|20.36667|-75.2|0
El Loro|Guantánamo|20.08936|-74.81399|0
El Manguito|Guantánamo|20.3667|-75.102|0
El Manguito|Guantánamo|20.16128|-74.84897|0
El Manguito|Guantánamo|20.24735|-75.18599|0
El Mate|Guantánamo|20.13815|-74.82566|0
El Mije|Guantánamo|20.14147|-74.86166|0
El Mije|Guantánamo|20.14178|-74.86175|0
El Mijial|Guantánamo|20.1474|-74.51772|0
El Molino|Guantánamo|20.36197|-75.02389|0
El Mosquito|Guantánamo|20.28732|-74.9835|0
El Naranjo|Guantánamo|20.13903|-74.3075|0
El Naranjo|Guantánamo|20.43098|-74.61523|0
El Naranjo|Guantánamo|20.30261|-75.02775|0
El Oasis|Guantánamo|19.98039|-75.33433|0
El Palenque|Guantánamo|20.15444|-74.76139|0
El Palenque|Guantánamo|20.12225|-74.73337|0
El Palmar|Guantánamo|20.26535|-75.11375|0
El Palmar|Guantánamo|20.21347|-74.80219|0
El Pensamiento|Guantánamo|20.16806|-75.02306|0
El Peral|Guantánamo|20.1107|-75.18621|0
El Pinar de la Ceiba|Guantánamo|20.29997|-74.88833|0
El Pino|Guantánamo|20.37889|-74.53656|0
El Pino|Guantánamo|20.27778|-74.47639|0
El Plan Fijo|Guantánamo|20.06978|-74.93955|0
El Plátano|Guantánamo|20.1983|-74.65348|0
El Porvenir|Guantánamo|20.27811|-75.02459|0
El Pozanco|Guantánamo|20.09796|-74.68013|0
El Progreso|Guantánamo|22.68333|-83.16667|0
El Purial|Guantánamo|20.22428|-75.44772|0
El Quemado de Cuneira|Guantánamo|20.23309|-75.38023|0
El Ramón|Guantánamo|20.15447|-74.7414|0
El Recreo|Guantánamo|20.51093|-74.6771|0
El Retrato|Guantánamo|20.5|-75.18333|0
El Rincón|Guantánamo|20.09694|-75.32639|0
El Rincón|Guantánamo|20.12219|-74.34072|0
El Roble|Guantánamo|20.28984|-74.42199|0
El Rosal|Guantánamo|20.05303|-74.59338|0
El Salado|Guantánamo|20.07641|-74.65243|0
El Salvador|Guantánamo|20.22|-75.23042|0
El Sigual|Guantánamo|20.21997|-75.0905|0
El Silencio|Guantánamo|20.05207|-75.3783|0
El Silencio|Guantánamo|20.28096|-75.03905|0
El Sitio|Guantánamo|20.27877|-74.51919|0
El Suspiro|Guantánamo|19.95806|-75.38694|0
El Toro|Guantánamo|20.32746|-75.31872|0
El Tropezón|Guantánamo|20.06437|-75.46017|0
El Valor|Guantánamo|20.14018|-74.45867|0
El Yagrumo|Guantánamo|20.21681|-74.6395|0
El Yarey|Guantánamo|20.15853|-75.11065|0
El Ñame|Guantánamo|20.19024|-74.62498|0
Escondida|Guantánamo|20.36663|-75.26727|0
Explanada de Duaba|Guantánamo|20.21695|-74.63855|0
Felicidad|Guantánamo|20.28724|-75.04389|0
Filipinas|Guantánamo|20.02843|-75.3921|0
Florida|Guantánamo|20.25805|-75.14171|0
Gil Hierrezuelo|Guantánamo|20.28283|-75.34235|0
Giralt|Guantánamo|20.13436|-75.11664|0
Glorieta|Guantánamo|20.04233|-75.08372|0
Gran Tierra|Guantánamo|20.42997|-75.34169|0
Gran Tierra|Guantánamo|20.18921|-74.22821|0
Guaibano Abajo|Guantánamo|20.14278|-74.82667|0
Guaibanó|Guantánamo|20.15688|-74.81683|0
Guajacal|Guantánamo|20.09018|-74.63999|0
Guajimero|Guantánamo|20.14194|-74.36361|0
Guamá Dos|Guantánamo|20.29744|-74.47026|0
Guanacón Dos|Guantánamo|20.34651|-74.52298|0
Guandao|Guantánamo|20.28881|-74.36291|0
Guantánamo|Guantánamo|20.14444|-75.20917|272801
Guaso|Guantánamo|20.23167|-75.16833|0
Guayabal del Perú|Guantánamo|20.34174|-75.14021|0
Güiniao|Guantánamo|20.30667|-74.42667|0
Hacienda Imías|Guantánamo|20.08333|-74.65|0
Hacienda los Llanos|Guantánamo|20.13333|-74.28333|0
Hatibonico|Guantánamo|19.91944|-75.32|0
Hicotea|Guantánamo|20.01852|-75.39905|0
Honduras|Guantánamo|20.2111|-75.1274|0
Héctor Infante|Guantánamo|20.17327|-75.09232|0
Iguanabano|Guantánamo|20.03299|-75.33994|0
Imías|Guantánamo|20.06935|-74.63112|0
Inojal|Guantánamo|20.37111|-74.70722|0
Jagueyón|Guantánamo|20.40081|-75.3104|0
Jaibo Abajo|Guantánamo|20.13833|-75.225|0
Jaitecico|Guantánamo|20.24689|-74.48551|0
Jamaica|Guantánamo|20.19507|-75.14357|0
Jamal|Guantánamo|20.28177|-74.42865|0
Jaragua|Guantánamo|20.53581|-74.70388|0
Javilla|Guantánamo|20.24306|-74.71111|0
Javilla Arriba|Guantánamo|20.23361|-74.70194|0
Jiguaney|Guantánamo|20.54084|-74.72381|0
Jobito|Guantánamo|20.19657|-75.27002|0
Jobo Arriba|Guantánamo|20.17691|-74.55442|0
Jobo Claro|Guantánamo|20.28693|-74.27455|0
Jobo Dulce|Guantánamo|20.31136|-74.46557|0
Jorge Prieto|Guantánamo|20.14033|-75.13989|0
Juana Josefa|Guantánamo|20.11417|-74.33472|0
Jucaral|Guantánamo|20.32065|-74.97152|0
Juncal|Guantánamo|20.37474|-74.58632|0
Kilómetro Cincuenta y Dos|Guantánamo|20.22241|-75.36682|0
La Aguada|Guantánamo|20.01804|-74.89284|0
La Aguada de la Palma|Guantánamo|20.06148|-74.85486|0
La Aguada de los Bueyes|Guantánamo|20.08084|-75.22866|0
La Alegría|Guantánamo|20.31761|-74.8795|0
La Alegría|Guantánamo|20.26976|-74.41577|0
La Amelia|Guantánamo|20.35043|-75.24733|0
La Anguila|Guantánamo|20.21667|-75.41667|0
La Asunción|Guantánamo|20.17424|-74.23332|0
La Atención|Guantánamo|20.14788|-74.41942|0
La Bamba|Guantánamo|20.36494|-75.00339|0
La Burunela|Guantánamo|20.18741|-75.10105|0
La Cachucha|Guantánamo|20.20842|-74.64762|0
La Cagueyba|Guantánamo|20.13311|-74.35109|0
La Caldera|Guantánamo|20.28972|-74.85722|0
La Caldera|Guantánamo|20.26056|-74.99472|0
La Calzada de Capiro|Guantánamo|20.23312|-74.41227|0
La Carbonera|Guantánamo|20.08917|-74.49931|0
La Caridad de los Indios|Guantánamo|20.24291|-74.93564|0
La Carolina|Guantánamo|20.36072|-75.02471|0
La Ceiba|Guantánamo|20.21844|-74.28524|0
La Ceremonia|Guantánamo|20.39361|-74.90944|0
La Chivera|Guantánamo|20.05455|-74.60691|0
La Cidra|Guantánamo|20.31667|-75.33333|0
La Cidra|Guantánamo|20.23333|-74.43333|0
La Cidra|Guantánamo|20.26458|-74.41811|0
La Clarita|Guantánamo|20.3|-75.01667|0
La Clemencia Nueva|Guantánamo|20.21774|-75.16742|0
La Clotilde|Guantánamo|20.20896|-75.14396|0
La Colonia|Guantánamo|20.33537|-75.33111|0
La Colorada|Guantánamo|20.01259|-74.97136|0
La Comunal|Guantánamo|20.25213|-75.43606|0
La Confianza|Guantánamo|20.10006|-75.21794|0
La Confianza|Guantánamo|20.20478|-75.45199|0
La Conguería|Guantánamo|20.2848|-75.05026|0
La Cortina|Guantánamo|20.36342|-75.12825|0
La Criolla|Guantánamo|20.19946|-74.76766|0
La Cristalina|Guantánamo|20.18331|-75.00479|0
La Cruzada|Guantánamo|20.13333|-74.35|0
La Cuaba|Guantánamo|20.135|-75.09472|0
La Cuaba|Guantánamo|20.18788|-74.57149|0
La Cuabita|Guantánamo|20.38295|-74.99352|0
La Cubana|Guantánamo|20.29028|-75.02139|0
La Cucavara|Guantánamo|20.23444|-74.27333|0
La Cuchilla|Guantánamo|20.18513|-74.29576|0
La Cuchilla|Guantánamo|20.13856|-74.37323|0
La Cueva|Guantánamo|20.44391|-74.57494|0
La Cueva|Guantánamo|19.99647|-75.46832|0
La Cueva|Guantánamo|20.24459|-75.04053|0
La Demajagua|Guantánamo|20.38047|-75.07235|0
La Demajagua|Guantánamo|20.17778|-74.64778|0
La Deseada|Guantánamo|20.32861|-75.14385|0
La Dolorita|Guantánamo|20.28561|-74.26031|0
La Dora|Guantánamo|20.22245|-75.46307|0
La Dorada|Guantánamo|20.19306|-75.05556|0
La Ermita|Guantánamo|20.341|-74.56587|0
La Escondida|Guantánamo|20.26181|-74.93813|0
La Esperanza|Guantánamo|20.32416|-74.54092|0
La Explanada del Duaba|Guantánamo|20.22516|-74.64406|0
La Faldiguera|Guantánamo|20.31278|-74.65833|0
La Fangosa|Guantánamo|20.42597|-75.09148|0
La Florida|Guantánamo|20.29954|-74.52511|0
La Folí|Guantánamo|20.35|-75.15|0
La Gejira|Guantánamo|20.08583|-74.51028|0
La Guanábana|Guantánamo|20.31074|-75.37773|0
La Guanábana|Guantánamo|19.96374|-75.40566|0
La Guásima|Guantánamo|20.12483|-74.48069|0
La Güira|Guantánamo|20.10501|-74.27875|0
La Güira|Guantánamo|20.1438|-74.3362|0
La Güira|Guantánamo|20.26439|-75.09034|0
La Higuereta|Guantánamo|20.07395|-75.42448|0
La Indiana|Guantánamo|20.35166|-75.29807|0
La Isabelita|Guantánamo|20.39931|-75.3309|0
La Jabilla|Guantánamo|20.04132|-75.21982|0
La Jabilla|Guantánamo|20.03095|-75.22903|0
La Jaiba|Guantánamo|20.37706|-75.01318|0
La Jaragua|Guantánamo|20.4879|-74.6363|0
La Jua|Guantánamo|20.36667|-75.26667|0
La Juba|Guantánamo|20.11165|-74.27331|0
La Juba|Guantánamo|20.14403|-74.60614|0
La Jía|Guantánamo|20.3|-74.96667|0
La Lechuza|Guantánamo|20.1375|-74.48944|0
La Lima|Guantánamo|20.28832|-75.38578|0
La Lisa|Guantánamo|20.48443|-74.63379|0
La Lola|Guantánamo|20.22222|-75.19444|0
La Lola|Guantánamo|20.18449|-75.14394|0
La Luisa|Guantánamo|20.19271|-75.13085|0
La Luna|Guantánamo|20.08361|-74.46889|0
La Línea|Guantánamo|20.12417|-75.01778|0
La Martha|Guantánamo|20.24939|-74.73266|0
La Maya|Guantánamo|20.18333|-74.23333|0
La Mesa Abajo|Guantánamo|20.12803|-74.26498|0
La Mora|Guantánamo|20.35|-75.36667|0
La Mula|Guantánamo|20.25474|-74.27768|0
La Munición|Guantánamo|20.40259|-75.04716|0
La Máquina|Guantánamo|20.19141|-74.22702|0
La Ninfa|Guantánamo|20.29754|-75.18946|0
La Novilla|Guantánamo|20.41991|-75.12355|0
La Olla|Guantánamo|20.15734|-74.31941|0
La Palizada|Guantánamo|20.29239|-75.3542|0
La Palma de Tiro|Guantánamo|20.39669|-74.98331|0
La Pasana|Guantánamo|20.33639|-74.49444|0
La Pedrera|Guantánamo|20.20139|-75.08222|0
La Pedrera|Guantánamo|20.23282|-75.30215|0
La Perla|Guantánamo|20.31837|-75.03624|0
La Perrera|Guantánamo|20.35213|-74.6381|0
La Perrera|Guantánamo|20.14561|-74.7407|0
La Planta|Guantánamo|20.34874|-74.62575|0
La Playa|Guantánamo|20.05582|-74.61965|0
La Playa|Guantánamo|20.05628|-74.61557|0
La Prenda|Guantánamo|20.35|-75.05|0
La Prieta|Guantánamo|20.16576|-74.25411|0
La Punta|Guantánamo|20.37485|-75.32922|0
La Púa|Guantánamo|20.29052|-74.46437|0
La Quijada|Guantánamo|20.34532|-75.33581|0
La Ranchería|Guantánamo|20.27028|-74.91604|0
La Recontra|Guantánamo|20.36861|-74.55389|0
La Redonda|Guantánamo|19.92336|-75.36208|0
La Redonda|Guantánamo|20.28437|-74.94536|0
La Reforma|Guantánamo|20.16556|-75.22806|0
La Rencontra|Guantánamo|20.3691|-74.55|0
La Rosa de San Carlos|Guantánamo|20.1349|-75.09612|0
La Sabaneta|Guantánamo|20.23359|-74.4532|0
La Sabrosa|Guantánamo|20.12583|-74.31917|0
La Salvadora|Guantánamo|20.17|-74.26694|0
La Somanta|Guantánamo|20.38888|-75.21207|0
La Sombrilla|Guantánamo|20.08988|-75.12948|0
La Tagua|Guantánamo|20.3611|-75.15894|0
La Tinta|Guantánamo|20.12266|-74.33954|0
La Tontina|Guantánamo|20.0402|-75.47182|0
La Trocha|Guantánamo|20.14389|-74.43583|0
La Tuza|Guantánamo|20.4411|-75.17632|0
La Vega|Guantánamo|20.16204|-74.25463|0
La Vega de Nibujón|Guantánamo|20.50568|-74.6497|0
La Vega de Taco|Guantánamo|20.51571|-74.68197|0
La Vega de Tacobay|Guantánamo|20.51957|-74.68589|0
La Victoria|Guantánamo|20.3|-75.2|0
La Yagruma|Guantánamo|20.20217|-74.22106|0
La Yega|Guantánamo|20.15179|-74.70022|0
La Zona|Guantánamo|20.41667|-75.2|0
La Zona|Guantánamo|20.26639|-74.82|0
La Zonita|Guantánamo|20.20821|-74.80521|0
Laguna del Jobo|Guantánamo|19.99343|-75.25463|0
Lagunita|Guantánamo|20.14836|-74.35368|0
Lagunita|Guantánamo|20.2036|-74.40367|0
Lagunita|Guantánamo|20.2572|-74.51401|0
Lagunita|Guantánamo|20.33393|-74.90062|0
Lagunita Abajo|Guantánamo|20.17157|-74.83475|0
Lagunita Abajo|Guantánamo|20.1757|-74.5476|0
Lagunita Arriba|Guantánamo|20.17111|-74.53734|0
Lajas|Guantánamo|20.08356|-75.17345|0
Lajas|Guantánamo|20.08355|-75.1735|0
Lajas|Guantánamo|20.4031|-75.0802|0
Lajas de Caujerí|Guantánamo|20.15012|-74.79949|0
Las Calabazas|Guantánamo|20.26571|-74.72856|0
Las Canas|Guantánamo|20.07361|-74.42222|0
Las Casimba|Guantánamo|20.21322|-74.20885|0
Las Catorce Viviendas|Guantánamo|20.12593|-75.32085|0
Las Cruces|Guantánamo|20.14306|-74.51833|0
Las Cuchillas|Guantánamo|20.30494|-74.45799|0
Las Delicias|Guantánamo|20.14808|-75.01571|0
Las Delicias|Guantánamo|20.33088|-74.56557|0
Las Minas|Guantánamo|20.27127|-74.5321|0
Las Pailas|Guantánamo|20.00583|-75.18889|0
Las Trincheras|Guantánamo|20.17528|-74.97167|0
Las Ánimas|Guantánamo|20.25833|-74.89278|0
Lavadero|Guantánamo|20.25323|-74.24994|0
Lebeche|Guantánamo|20.17556|-74.36722|0
Lechero Abajo|Guantánamo|20.27891|-75.43986|0
Levisa|Guantánamo|20.22694|-74.92471|0
Levisa|Guantánamo|20.31152|-74.95098|0
Ligornio|Guantánamo|20.13206|-74.48463|0
Limonal|Guantánamo|20.11893|-74.24832|0
Limonar|Guantánamo|20.35521|-75.31976|0
Limoncito Abajo|Guantánamo|20.31702|-75.36353|0
Limones|Guantánamo|20.07362|-75.27889|0
Limones|Guantánamo|20.25149|-74.22793|0
Limones|Guantánamo|20.16629|-74.51874|0
Limones Dieciséis|Guantánamo|20.19759|-75.35518|0
Limones de Maisí|Guantánamo|20.22722|-74.16846|0
Loma Blanca|Guantánamo|20.16654|-75.0311|0
Loma Cuchilla de Salas|Guantánamo|20.29466|-74.40846|0
Loma de Soledad|Guantánamo|20.26917|-74.36028|0
Loma el Cayo|Guantánamo|20.1575|-74.3475|0
Los Abiertos|Guantánamo|20.13918|-74.70274|0
Los Arados|Guantánamo|20.19539|-74.23265|0
Los Asientos|Guantánamo|20.17349|-74.78762|0
Los Asientos|Guantánamo|20.15253|-74.46862|0
Los Calderos|Guantánamo|20.139|-74.59635|0
Los Camambúes|Guantánamo|20.3125|-75.02333|0
Los Caminos|Guantánamo|20.30472|-74.47917|0
Los Cañitos|Guantánamo|19.98284|-74.98783|0
Los Cedros Abajo|Guantánamo|20.21705|-74.25622|0
Los Corrales|Guantánamo|20.12836|-74.61611|0
Los Corrales|Guantánamo|20.29953|-74.72516|0
Los Gallegos|Guantánamo|20.12993|-74.40997|0
Los Guaranos|Guantánamo|20.11223|-74.86095|0
Los Güiros|Guantánamo|20.11575|-75.20618|0
Los Hoyos de Sabanilla|Guantánamo|20.27631|-74.46343|0
Los Jagüeyes|Guantánamo|20.16523|-74.40464|0
Los Jamales|Guantánamo|20.15509|-74.31071|0
Los Lechugos|Guantánamo|20.18389|-74.59736|0
Los Letreros|Guantánamo|20.19972|-74.86028|0
Los Llanos|Guantánamo|20.15564|-74.25858|0
Los Llanos|Guantánamo|20.36038|-74.81198|0
Los Machitos|Guantánamo|20.17152|-75.0118|0
Los Mulos|Guantánamo|20.20756|-74.72372|0
Los Muros|Guantánamo|20.09274|-74.29067|0
Los Naranjos|Guantánamo|20.01914|-74.87839|0
Los Negros|Guantánamo|20.27945|-74.85408|0
Los Oasis|Guantánamo|20.35587|-75.28435|0
Los Planitos|Guantánamo|20.14092|-74.27215|0
Los Quemados|Guantánamo|20.27592|-74.25583|0
Los Ranchos|Guantánamo|20.23742|-74.28424|0
Los Saos|Guantánamo|20.13787|-74.45722|0
Los Siguatos|Guantánamo|20.06071|-74.85135|0
Los Tibet|Guantánamo|20.11861|-74.33278|0
Los Tubos|Guantánamo|20.35835|-75.14948|0
Los Ñames|Guantánamo|20.26667|-75.45|0
Mabujabo|Guantánamo|20.36666|-74.53243|0
Maca Abajo|Guantánamo|20.04713|-75.38459|0
Maca Arriba|Guantánamo|20.05538|-75.45633|0
Macabi|Guantánamo|20.08094|-74.33101|0
Macambo|Guantánamo|20.0631|-74.74229|0
Madre Vieja|Guantánamo|20.49736|-74.65854|0
Madre Vieja|Guantánamo|20.3694|-74.959|0
Maguana|Guantánamo|20.46383|-74.58484|0
Maisí|Guantánamo|20.24673|-74.15181|28276
Majana|Guantánamo|20.33354|-74.44572|0
Majayara Dos|Guantánamo|20.33006|-74.45556|0
Majayara Uno|Guantánamo|20.33666|-74.4643|0
Malangal|Guantánamo|19.94385|-75.37663|0
Malpared Abajo|Guantánamo|20.38279|-75.12924|0
Malpared Arriba|Guantánamo|20.36504|-75.14182|0
Mameyal|Guantánamo|20.22131|-74.84936|0
Manacas Arriba|Guantánamo|20.14585|-74.58778|0
Manantial|Guantánamo|20.20633|-75.39292|0
Manatí|Guantánamo|20.1582|-75.09852|0
Mandinga|Guantánamo|20.27978|-74.31764|0
Manglito|Guantánamo|20.29331|-74.34813|0
Manuel Ortiz|Guantánamo|20.17444|-74.32083|0
Manuel Tames|Guantánamo|20.17979|-75.05337|0
Maqueicito|Guantánamo|20.07774|-75.07387|0
Maquey|Guantánamo|20.10831|-75.08289|0
Maraví|Guantánamo|20.4207|-74.55037|0
Mariana|Guantánamo|20.26297|-74.39656|0
Mariana|Guantánamo|20.12313|-74.80095|0
Marianal|Guantánamo|20.22661|-75.31405|0
Mariñón|Guantánamo|20.32336|-75.36737|0
Marrón|Guantánamo|20.06704|-74.50211|0
Martínez|Guantánamo|20.22278|-74.81694|0
María Quieta|Guantánamo|20.40804|-75.22469|0
Mata|Guantánamo|20.28599|-74.37437|0
Mata Abajo|Guantánamo|20.0275|-75.22|0
Maya|Guantánamo|20.15006|-74.77616|0
Media Luna|Guantánamo|20.23894|-75.24524|0
Mengana|Guantánamo|20.17|-75.04778|0
Mesa Abajo|Guantánamo|20.29387|-74.24191|0
Miramar|Guantánamo|20.52621|-74.68845|0
Mon Repos|Guantánamo|20.045|-75.47444|0
Monona|Guantánamo|20.13778|-75.19278|0
Monte Alto|Guantánamo|20.28333|-75.08333|0
Monte Oscuro|Guantánamo|20.20239|-74.61693|0
Monte Verde|Guantánamo|20.31481|-75.0079|0
Montecristo|Guantánamo|20.11738|-74.26967|0
Montgomery|Guantánamo|20.14492|-75.17516|0
Morel|Guantánamo|20.48815|-74.63539|0
Mosquitero|Guantánamo|20.245|-74.41902|0
Mártires de la Frontera|Guantánamo|19.98529|-75.11143|0
Naguaraje|Guantánamo|20.48369|-74.60655|0
Naranjal|Guantánamo|20.38636|-74.56654|0
Naranjo Dulce|Guantánamo|20.06992|-75.3687|0
Naval Station Guantanamo Bay|Guantánamo|19.91579|-75.14385|6100
Navarrete|Guantánamo|20.13139|-75.3875|0
Navas|Guantánamo|20.48326|-74.6147|0
Negrito|Guantánamo|20.36667|-74.63333|0
Niceto Pérez|Guantánamo|20.11684|-75.32815|0
Niceto Pérez|Guantánamo|20.08694|-75.30889|0
Niña Bonita|Guantánamo|20.28083|-74.41528|0
Ocho de Octubre|Guantánamo|20.04153|-75.29419|0
Ojo de Agua|Guantánamo|20.20645|-74.9156|0
Ojo de Agua|Guantánamo|20.1822|-75.43842|0
Ojo de Agua|Guantánamo|19.97632|-75.41615|0
Ojo de Agua|Guantánamo|20.25519|-74.31187|0
Ojo de Agua|Guantánamo|20.32404|-74.46306|0
Olimpo|Guantánamo|20.34404|-75.3109|0
Oquendo|Guantánamo|20.06761|-74.80464|0
Ovando Arriba|Guantánamo|20.15278|-74.2925|0
Ovando del Medio|Guantánamo|20.14757|-74.26702|0
Palenque|Guantánamo|20.36479|-74.96982|0
Palenque|Guantánamo|19.97279|-75.44979|0
Palenque Arriba|Guantánamo|20.35284|-74.97824|0
Palenque Gil|Guantánamo|20.36189|-74.9527|0
Palenquito|Guantánamo|20.2194|-74.9608|0
Palenquito Arriba|Guantánamo|20.23027|-74.97737|0
Palma Clara|Guantánamo|20.20367|-74.46833|0
Palma Mocha|Guantánamo|20.09496|-75.40754|0
Palma de Guinea|Guantánamo|20.29774|-74.93489|0
Palma de San Juan|Guantánamo|20.15249|-75.26047|0
Palma de la Cruz|Guantánamo|20.41605|-75.20972|0
Palmar Abajo|Guantánamo|20.2587|-75.11944|0
Palmarejo Arriba|Guantánamo|20.28149|-74.4562|0
Palmarito|Guantánamo|20.40796|-75.3258|0
Palmarito|Guantánamo|20.28333|-75.05|0
Palmarito|Guantánamo|20.15859|-74.79673|0
Palo Gordo|Guantánamo|20.23733|-74.45508|0
Palo Gordo Arriba|Guantánamo|20.26778|-74.45194|0
Pan de Azúcar|Guantánamo|20.05694|-74.79611|0
Paraguay|Guantánamo|20.05587|-75.14041|0
Paso Bambú|Guantánamo|20.10028|-75.23361|0
Paso Burenes|Guantánamo|20.10778|-75.22944|0
Paso La Yegua|Guantánamo|20.09076|-74.72656|0
Paso Llano|Guantánamo|20.2611|-74.94575|0
Paso de Cuba|Guantánamo|20.24075|-74.4574|0
Paso de Toa|Guantánamo|20.39636|-74.54596|0
Patana Abajo|Guantánamo|20.16832|-74.19675|0
Patana Arriba|Guantánamo|20.17836|-74.20745|0
Pedrera|Guantánamo|20.31667|-74.43333|0
Perseverancia|Guantánamo|20.2186|-75.26177|0
Peña Blanca|Guantánamo|20.36181|-74.92213|0
Phillips Park|Guantánamo|19.895|-75.16472|0
Picoteo|Guantánamo|20.20841|-74.38583|0
Piedra Caimán|Guantánamo|20.05833|-75.26376|0
Pilones|Guantánamo|20.12293|-74.85532|0
Pinar de Ceiba|Guantánamo|20.28211|-74.89554|0
Pinares|Guantánamo|20.38972|-74.9825|0
Platanal|Guantánamo|20.085|-75.1475|0
Platanito|Guantánamo|20.39144|-75.10231|0
Playa Blanca|Guantánamo|20.07472|-74.30364|0
Playa Borracho|Guantánamo|19.88937|-75.37831|0
Playa Sabanalamar|Guantánamo|20.04576|-74.80136|0
Playa Uvero|Guantánamo|19.91868|-74.9952|0
Playa Yacabo|Guantánamo|20.0565|-74.69175|0
Playa de Boma|Guantánamo|20.305|-74.41|0
Playitas|Guantánamo|20.06972|-74.48806|0
Poblado Boca de Jaguaní|Guantánamo|20.37806|-74.69472|0
Poblado Boca de Miel|Guantánamo|20.33667|-74.47222|0
Posanquito|Guantánamo|20.07916|-74.74826|0
Potrero San Antonio|Guantánamo|20.23111|-75.11111|0
Pozo Azul|Guantánamo|20.42596|-75.19644|0
Pozo Azul|Guantánamo|20.1875|-74.81639|0
Pueblo Viejo|Guantánamo|20.23109|-74.2253|0
Punta La Yana|Guantánamo|20.07658|-74.40878|0
Purial Diez|Guantánamo|20.22818|-75.44964|0
Puriales Abajo|Guantánamo|20.23716|-74.24814|0
Puriales Arriba|Guantánamo|20.22121|-74.2246|0
Puriales de Caujerí|Guantánamo|20.22175|-74.80425|0
Quebrada del Maquey|Guantánamo|20.13056|-75.04056|0
Quemados|Guantánamo|20.23833|-74.18722|0
Quibijancito|Guantánamo|20.25191|-74.73358|0
Quibiján|Guantánamo|20.34243|-74.6569|0
Quiebrahacha|Guantánamo|20.30111|-74.895|0
Quince Minutos|Guantánamo|19.98472|-74.97877|0
Raisú|Guantánamo|20.37934|-74.93012|0
Ramón de las Yaguas|Guantánamo|19.93504|-75.40464|0
Rancho Grande|Guantánamo|20.22729|-75.40059|0
Rancho Grande|Guantánamo|20.05461|-75.21798|0
Rancho Nuevo|Guantánamo|20.22808|-74.90951|0
Rancho Viejo|Guantánamo|20.38518|-74.98728|0
Rebollar|Guantánamo|20.14073|-74.96164|0
Ribera|Guantánamo|20.35898|-74.53338|0
Riito|Guantánamo|20.39359|-74.92255|0
Rinconcito|Guantánamo|20.39195|-75.12444|0
Rincones|Guantánamo|20.38861|-75.06444|0
Rosita|Guantánamo|20.36167|-74.86528|0
Ruta Martiana|Guantánamo|20.07337|-75.01925|0
Río Frío|Guantánamo|20.13118|-75.38766|0
Río Guayabal de Yateras|Guantánamo|20.36667|-75.01667|25753
Río Seco|Guantánamo|20.07959|-74.38596|0
Río Seco|Guantánamo|20.18056|-74.26583|0
Río del Medio|Guantánamo|20.1169|-74.63103|0
Sabana|Guantánamo|20.28125|-74.2607|0
Sabana del Corojo|Guantánamo|20.11544|-74.78376|0
Sabanalamar|Guantánamo|20.13725|-74.80462|0
Sabaneta|Guantánamo|20.41924|-75.33809|0
Sabaneta|Guantánamo|20.16373|-74.81973|0
Sabanilla|Guantánamo|20.25323|-74.4608|0
Saburén|Guantánamo|20.36821|-75.01884|0
Saibá|Guantánamo|20.31898|-74.47057|0
Salina Macambo|Guantánamo|20.04425|-74.79021|0
Saltadero|Guantánamo|20.33333|-75.43333|0
Salto el Jíbaro|Guantánamo|20.28083|-74.80222|0
Salvador|Guantánamo|20.22051|-75.23046|0
San Andrés|Guantánamo|20.29935|-74.96823|0
San Andrés|Guantánamo|20.16529|-75.35617|0
San Antonio|Guantánamo|20.35|-74.46667|0
San Antonio|Guantánamo|20.32028|-74.55056|0
San Antonio|Guantánamo|20.18261|-74.53614|0
San Antonio de Lajas|Guantánamo|20.28333|-75.33333|0
San Antonio del Sur|Guantánamo|20.05722|-74.80961|0
San Bartolo|Guantánamo|20.23333|-75.4|0
San Carlos|Guantánamo|20.15594|-75.14829|0
San Emilio|Guantánamo|20.18046|-75.12693|0
San Esteban|Guantánamo|20.35|-75.25|0
San Fernando|Guantánamo|20.32885|-75.44504|0
San Fernando|Guantánamo|19.99784|-75.45479|0
San Fernando Abajo|Guantánamo|20.29316|-75.11573|0
San German Arriba|Guantánamo|20.21094|-74.48628|0
San Germán Abajo|Guantánamo|20.22065|-74.4982|0
San Idelfonso|Guantánamo|20.19111|-75.22806|0
San Ignacio|Guantánamo|20.10394|-74.62248|0
San Jacobo|Guantánamo|20.31197|-75.2615|0
San José|Guantánamo|20.31667|-75.25|0
San José|Guantánamo|20.36372|-75.03062|0
San José de Banito|Guantánamo|20.27053|-75.31835|0
San José de las Lajas|Guantánamo|20.23906|-75.27057|0
San Justo|Guantánamo|20.14444|-75.1875|0
San Lucas|Guantánamo|20.23767|-74.18164|0
San Luis|Guantánamo|20.29324|-74.43727|0
San Luis de Potosí|Guantánamo|20.34086|-75.20282|0
San Manuel|Guantánamo|20.2126|-75.37599|0
San Mateo|Guantánamo|20.44119|-75.14721|0
San Miguel|Guantánamo|20.19852|-75.16376|0
San Pedro|Guantánamo|20.2083|-75.10673|0
San Pedro|Guantánamo|20.16542|-75.22871|0
San Rafael|Guantánamo|20.14758|-75.07019|0
San Rafael|Guantánamo|20.3854|-74.96891|0
San Rafael|Guantánamo|20.31139|-74.4575|0
San Ramón|Guantánamo|20.19827|-74.28192|0
San Salvador|Guantánamo|20.27944|-74.32083|0
Santa Catalina|Guantánamo|20.41781|-75.17795|0
Santa Catarina|Guantánamo|20.12667|-75.30111|0
Santa Cecilia|Guantánamo|20.14021|-75.13872|0
Santa Cruz|Guantánamo|20.26667|-74.46667|0
Santa Emilia|Guantánamo|20.05611|-75.48417|0
Santa Fé Arriba|Guantánamo|20.24806|-75.2179|0
Santa Lucrecia|Guantánamo|20.27001|-74.3221|0
Santa Marta|Guantánamo|20.1456|-74.25201|0
Santa María|Guantánamo|20.17038|-75.18647|0
Santa María|Guantánamo|20.04819|-75.28158|0
Santa María|Guantánamo|20.26496|-74.46701|0
Santa María|Guantánamo|20.52483|-74.69973|0
Santa Rita|Guantánamo|20.28333|-75.08333|0
Santa Rita|Guantánamo|20.18963|-75.40755|0
Santa Rita|Guantánamo|20.20087|-74.24489|0
Santa Rosa|Guantánamo|20.26667|-74.43333|0
Santa Rosa|Guantánamo|20.18798|-75.21504|0
Santa Rosa|Guantánamo|20.28052|-74.27694|0
Santa Rosa|Guantánamo|20.34459|-74.54025|0
Santa Teresa|Guantánamo|20.13076|-74.97021|0
Santana|Guantánamo|20.33642|-75.04193|0
Santo Domingo|Guantánamo|20.4002|-75.36481|0
Santo Domingo|Guantánamo|20.35314|-75.20024|0
Sao de los Indios|Guantánamo|20.21028|-74.82972|0
Segundo Frente|Guantánamo|20.11267|-74.80734|0
Sempré|Guantánamo|20.22535|-75.2739|0
Sexta Parte del Purial|Guantánamo|20.3|-75.26667|0
Sierra Guayabal|Guantánamo|20.31667|-75.01667|0
Sierra Verde|Guantánamo|20.11444|-74.30056|0
Soledad|Guantánamo|20.21164|-74.39743|0
Soledad de Mandiga|Guantánamo|20.28518|-74.30551|0
Soledad del Mango|Guantánamo|20.26887|-75.41158|0
Sumidero|Guantánamo|20.32333|-74.5475|0
Sánchez|Guantánamo|20.37889|-74.93028|0
Tabajó|Guantánamo|20.36447|-74.59083|0
Taco|Guantánamo|20.52134|-74.66512|0
Tacre|Guantánamo|20.06348|-74.52982|0
Tesalia|Guantánamo|20.13944|-75.28944|0
Tibet Abajo|Guantánamo|19.97581|-75.43583|0
Tibet Arriba|Guantánamo|19.97984|-75.44969|0
Tibet Centro|Guantánamo|19.97703|-75.44699|0
Tibísial|Guantánamo|20.12988|-74.58398|0
Tiguabos|Guantánamo|20.23696|-75.35253|0
Toa|Guantánamo|20.38778|-74.54694|0
Torre|Guantánamo|20.36528|-74.95333|0
Tortuguilla|Guantánamo|19.97495|-74.93427|0
Trece de Agosto|Guantánamo|19.88944|-75.37806|0
Tres Cupeyes|Guantánamo|20.2275|-74.725|0
Tres Palmas|Guantánamo|20.10589|-74.3992|0
Tres Veredas|Guantánamo|20.31448|-74.55419|0
Tribilín|Guantánamo|20.30444|-74.85344|0
Turey|Guantánamo|20.35412|-74.51173|0
Ullao|Guantánamo|19.98892|-75.32093|0
Uveral|Guantánamo|20.05041|-75.25161|0
Vega Grande|Guantánamo|20.41667|-75.1|0
Vega Grande|Guantánamo|20.13889|-74.70111|0
Vega Grande|Guantánamo|20.17483|-74.97195|0
Vega Larga|Guantánamo|20.30936|-74.48551|0
Vega Yumurí|Guantánamo|20.21639|-74.28361|0
Vega de Cedro|Guantánamo|20.34355|-74.89917|0
Vega del Cedro|Guantánamo|20.27278|-74.95389|0
Vega del Jobo|Guantánamo|20.16623|-74.5187|0
Vega del Toro|Guantánamo|20.27255|-74.95444|0
Veguita|Guantánamo|20.13667|-74.98028|0
Veguita|Guantánamo|20.13361|-74.48167|0
Veguita Amarilla|Guantánamo|20.2359|-74.36249|0
Veguita Prieta|Guantánamo|20.19278|-74.37722|0
Veguita del Sur|Guantánamo|20.1151|-74.48457|0
Verraco|Guantánamo|20.01806|-75.37222|0
Vertientes|Guantánamo|20.20088|-74.28218|0
Viaya|Guantánamo|20.24843|-74.38869|0
Viento Frío|Guantánamo|20.28412|-74.73175|0
Vilorio|Guantánamo|20.08707|-75.30898|0
Virginia|Guantánamo|20.28793|-75.0539|0
Vista Alegre|Guantánamo|20.16156|-74.26831|0
Vista Hermosa|Guantánamo|20.12944|-75.23472|0
Washington|Guantánamo|19.99027|-75.42586|0
Y Griega|Guantánamo|20.39075|-74.54867|0
Yacabo Abajo|Guantánamo|20.06212|-74.68333|0
Yambeque|Guantánamo|20.32329|-75.29275|0
Yara|Guantánamo|20.32252|-74.43382|0
Yarenzal|Guantánamo|20.15824|-74.32865|0
Yateritas|Guantánamo|19.99723|-74.99649|0
Yateritas|Guantánamo|19.99583|-74.99361|0
Yumuri Abajo|Guantánamo|20.18704|-74.48118|0
Yumuri de Picoteo|Guantánamo|20.20223|-74.38197|0
Yumurí del Sur|Guantánamo|20.18914|-74.48353|0
Álvarez|Guantánamo|20.21667|-75.46667|0
Afliges|Holguín|20.63982|-75.24178|0
Agua Amarilla|Holguín|21.02566|-75.71675|0
Aguacate|Holguín|20.77028|-76.62393|0
Aguada de Los Peña|Holguín|21.07764|-76.33102|0
Aguada de Piedra|Holguín|21.10562|-75.84743|0
Aguada de los Mariño|Holguín|21.07259|-76.33771|0
Aguas Claras|Holguín|20.9485|-76.27094|0
Aguas Gordas|Holguín|21.0822|-75.71729|0
Aguas Verdes|Holguín|20.68072|-76.0328|0
Alcalá|Holguín|20.8442|-76.01656|0
Alcalá|Holguín|20.84422|-76.01654|0
Alcarraza|Holguín|20.44733|-75.31971|0
Alcarraza Nueva|Holguín|20.44847|-75.33855|0
Alentado|Holguín|21.02208|-75.86801|0
Aletón Afuera|Holguín|20.9292|-76.07781|0
Alfonsito|Holguín|21.04833|-76.39972|0
Algodones|Holguín|20.56407|-76.26825|0
Algodones|Holguín|20.56401|-76.26823|0
Algodones Dos|Holguín|20.5705|-76.27623|0
Almengo|Holguín|20.85|-76.56667|0
Almirante|Holguín|20.94233|-76.19613|0
Altagracia|Holguín|20.64979|-76.5576|0
Altagracia Dos|Holguín|20.65023|-76.30011|0
Altagracia Tres|Holguín|20.65217|-76.31104|0
Altagracia Uno|Holguín|20.6585|-76.28646|0
Altamira|Holguín|20.86166|-76.01512|0
Alto Cedro|Holguín|20.51225|-75.9684|0
Alto de los Negritos|Holguín|20.42335|-75.23856|0
Altuna|Holguín|20.98544|-75.92137|0
Amansaguapo|Holguín|20.56372|-75.04599|0
Amasabo|Holguín|20.95779|-76.38915|0
Amparo|Holguín|20.60398|-76.1459|0
Amparo|Holguín|20.95|-76.25|0
Angostura|Holguín|20.46175|-75.62968|0
Anoncillo|Holguín|21.08056|-76.3375|0
Antilla|Holguín|20.83168|-75.73596|0
Antillita Dos|Holguín|20.85867|-75.78925|0
Antillita Seis|Holguín|20.85281|-75.76068|0
Antillita Tres|Holguín|20.85702|-75.77866|0
Antonio Maceo|Holguín|20.74848|-76.49712|0
Arango|Holguín|20.55|-75.96667|0
Arias|Holguín|20.73333|-75.6|0
Arroyito|Holguín|20.59286|-75.66824|0
Arroyo Blanco|Holguín|20.83657|-76.46671|0
Arroyo Blanco|Holguín|20.58333|-75.15|0
Arroyo Blanco|Holguín|20.98857|-75.86785|0
Arroyo Blanco|Holguín|20.66513|-75.58499|0
Arroyo Blanco|Holguín|21.02148|-76.49613|0
Arroyo Blanco del Sur|Holguín|20.73672|-76.39963|0
Arroyo Bueno|Holguín|20.44055|-74.81087|0
Arroyo Enmedio|Holguín|20.6141|-75.6816|0
Arroyo Hondo|Holguín|20.63996|-75.6826|0
Arroyo Seco|Holguín|21.06667|-76.4|0
Arroyo Seco|Holguín|21.04182|-76.39903|0
Arroyo Seco|Holguín|20.49252|-75.64246|0
Arroyo Seco|Holguín|20.51521|-75.74722|0
Arroyo de Agua|Holguín|20.92182|-75.96297|0
Arroyo de Agua|Holguín|20.93095|-75.96269|0
Arroyo de Oro|Holguín|21.06021|-75.87918|0
Arroyo del Medio|Holguín|21.06667|-75.73333|0
Arroyo del Medio|Holguín|21.05821|-75.94509|0
Arroyo del Medio|Holguín|20.87352|-76.0232|0
Arroyoncito|Holguín|21.0383|-76.18692|0
Arroyón|Holguín|21.04263|-76.18191|0
Arroyón|Holguín|20.63858|-75.30197|0
Asiento Molido|Holguín|20.90897|-76.10881|0
Aurelio Hevia|Holguín|20.49882|-75.86519|0
Babiney|Holguín|20.89336|-76.05146|0
Bagá|Holguín|20.7|-75.93333|0
Bagá Dos|Holguín|20.7243|-75.96783|0
Bajo del Cerro|Holguín|21.07376|-75.84771|0
Balsalobre|Holguín|20.95773|-75.78709|0
Banes|Holguín|20.96134|-75.72306|53104
Barajagua|Holguín|20.61034|-75.99416|0
Barajagua La Vieja|Holguín|20.58333|-76.0|0
Barajagua Uno|Holguín|20.66727|-76.00434|0
Barbarú|Holguín|20.62046|-75.13883|0
Barea|Holguín|20.98383|-75.88819|0
Bariay|Holguín|21.01682|-75.94647|0
Barrancones|Holguín|20.82663|-75.71992|0
Barrederas|Holguín|20.70113|-75.37608|0
Barrederas Número Seis|Holguín|20.71417|-75.36532|0
Barrio Güito|Holguín|20.95671|-76.63826|0
Bartolo|Holguín|20.58356|-75.189|0
Basulto|Holguín|21.05|-75.98333|0
Batey|Holguín|20.55|-75.06667|0
Batey|Holguín|20.83333|-75.83333|0
Bayamés|Holguín|20.81043|-76.00333|0
Bazán|Holguín|20.59072|-75.25501|0
Bazán Cuatro|Holguín|20.6105|-75.25713|0
Bejuco|Holguín|20.48705|-75.18651|0
Bejuquera|Holguín|20.5388|-75.18693|0
Beltrán|Holguín|20.61667|-76.03333|0
Benito|Holguín|20.6|-75.95|0
Bijarú|Holguín|20.89253|-75.89653|0
Birán|Holguín|20.52812|-75.8833|0
Birán Tres|Holguín|20.56395|-75.88071|0
Birán Uno|Holguín|20.57793|-75.87158|0
Blanco Uno|Holguín|20.54499|-75.93097|0
Blanquito|Holguín|21.10694|-76.36861|0
Blanquizal|Holguín|21.09806|-76.3053|0
Blanquizal|Holguín|20.60726|-75.70547|0
Boca de Tánamo|Holguín|20.70936|-75.32417|0
Bocas|Holguín|21.06993|-76.2732|0
Botija|Holguín|20.73333|-75.65|0
Bracito|Holguín|21.05568|-76.0433|0
Brazo|Holguín|20.60034|-75.44418|0
Brinquin|Holguín|20.61667|-74.75|0
Bruno Número Uno|Holguín|20.96667|-75.7|0
Buena Ventura|Holguín|20.60603|-75.84958|0
Buenaventura|Holguín|20.86337|-76.63903|0
Báguano|Holguín|20.75156|-76.02552|0
Báguano Viejo|Holguín|20.76664|-76.04734|0
Báguanos Viejo|Holguín|20.76294|-76.04707|0
Bélgica|Holguín|21.0213|-76.19589|0
Caballerías|Holguín|20.61348|-75.97329|0
Caballerías Uno|Holguín|20.63366|-75.95166|0
Cabaña de Centeno|Holguín|20.64304|-74.97387|0
Cabecito|Holguín|20.92376|-76.64012|0
Cabezo|Holguín|20.88944|-76.63611|0
Cabezo Dos|Holguín|20.91257|-76.6241|0
Cabezo Uno|Holguín|20.92711|-76.62007|0
Cabezuela|Holguín|20.86131|-76.44616|0
Cabonico|Holguín|20.66929|-75.46774|0
Cabonico Los Carboneros|Holguín|20.66321|-75.46467|0
Cabonico Obelisco|Holguín|20.6725|-75.47341|0
Cacao|Holguín|20.91813|-75.83173|0
Cacocum|Holguín|20.73682|-76.32622|42623
Caguarainal|Holguín|20.75064|-76.29128|0
Caimana|Holguín|20.67873|-75.70391|0
Cajimaya|Holguín|20.6641|-75.61101|0
Cajimaya|Holguín|20.6968|-75.61386|0
Calabaza Seis|Holguín|20.77822|-75.85337|0
Calabaza Tres|Holguín|20.80241|-75.84112|0
Calabaza Uno|Holguín|20.81606|-75.8392|0
Calabaza Veintidós|Holguín|20.75789|-75.87003|0
Calabazas|Holguín|20.45643|-75.36721|0
Calabraga|Holguín|20.57924|-75.86542|0
Calderón|Holguín|21.06904|-76.38984|0
Calderón|Holguín|21.06083|-76.14083|0
Calentura|Holguín|20.52561|-74.98454|0
Calentura Arriba|Holguín|20.52079|-74.98231|0
Calera|Holguín|20.56439|-76.12845|0
Caletones|Holguín|21.20872|-76.24409|0
Caletones|Holguín|21.2|-76.23333|0
Calichal|Holguín|20.86044|-76.36727|0
Calunga|Holguín|20.49324|-75.61811|0
Camacho|Holguín|20.93398|-75.70251|0
Camarones|Holguín|20.51254|-75.61236|0
Camayén|Holguín|20.90106|-76.03589|0
Camazán|Holguín|20.77832|-76.10467|0
Camazán Cañada de Majagua|Holguín|20.78086|-76.12771|0
Camilo|Holguín|20.55228|-76.36888|0
Camilo Cienfuegos|Holguín|20.74132|-75.65498|0
Canal Cinco|Holguín|20.71536|-75.28261|0
Canal Dos|Holguín|20.7064|-75.25614|0
Canal Tres|Holguín|20.6959|-75.27721|0
Canalito|Holguín|20.84212|-75.669|0
Canalitos|Holguín|20.72056|-76.5575|0
Cananova|Holguín|20.62893|-75.09454|0
Canapú|Holguín|20.49211|-75.91668|0
Candelaria|Holguín|21.06595|-76.24839|0
Candelaria|Holguín|21.05583|-76.25806|0
Candelaria|Holguín|20.80389|-76.20194|0
Candelaria Afuera|Holguín|21.05405|-76.22136|0
Candelaria Munilla|Holguín|21.05769|-76.23629|0
Canela|Holguín|21.07306|-75.86639|0
Cangrejera|Holguín|21.04435|-76.00326|0
Cano Cuatro|Holguín|20.94696|-75.69275|0
Cano Doce|Holguín|20.92154|-75.65895|0
Cano Once|Holguín|20.92222|-75.67606|0
Cano Seis|Holguín|20.93584|-75.68705|0
Canoa|Holguín|20.58333|-75.1|0
Cantarrana|Holguín|20.57398|-75.27004|0
Canteras|Holguín|20.9281|-75.78145|0
Cantimplora|Holguín|21.04503|-76.19422|0
Cantón|Holguín|21.07232|-75.92479|0
Carbonero|Holguín|20.73333|-75.47083|0
Cardet|Holguín|20.7|-76.13333|0
Carenerito|Holguín|20.72786|-75.46748|0
Carenero|Holguín|21.0846|-76.03071|0
Caridad|Holguín|20.95|-75.83333|0
Caridad|Holguín|20.85797|-76.53266|0
Caridad|Holguín|20.70056|-75.886|0
Caridad del Sitio El Palmar|Holguín|20.72443|-76.18659|0
Carlos Noris|Holguín|21.06444|-75.93249|0
Carpintero|Holguín|20.59984|-75.26708|0
Carrera Palmas|Holguín|20.95|-75.85|0
Carretera Presa|Holguín|20.83559|-76.30291|0
Carretera a Cristino Kilómetro 2|Holguín|20.76582|-76.32994|0
Carretera a Guardalavaca Kilómetro 16|Holguín|20.94255|-76.10592|0
Casa Colorada|Holguín|20.987|-76.41537|0
Casa de Piedra|Holguín|20.85187|-75.92605|0
Casablanca|Holguín|21.08333|-76.23333|0
Casanova|Holguín|20.87075|-76.14847|0
Cascarera|Holguín|20.64805|-75.30914|0
Caseta del Guarda|Holguín|20.5167|-75.7833|0
Casimba|Holguín|20.51036|-75.7989|0
Castellano Dos|Holguín|20.64957|-75.80727|0
Castro|Holguín|20.53329|-75.17863|0
Cauto Cinco|Holguín|20.50093|-76.23771|0
Cauto Pedregalón|Holguín|20.49322|-76.21862|0
Cauto Tres|Holguín|20.52268|-76.21471|0
Cayaguaní|Holguín|21.05|-75.91667|0
Cayo Acosta|Holguín|20.67702|-75.21719|0
Cayo Bariay|Holguín|21.0773|-76.0237|0
Cayo Cabrera|Holguín|21.02158|-75.91443|0
Cayo Cedro|Holguín|20.80425|-76.49381|0
Cayo Chico|Holguín|20.64435|-74.94999|0
Cayo Chiquito|Holguín|20.59164|-75.03803|0
Cayo Grande|Holguín|20.59286|-74.7708|0
Cayo Grande de Farallones|Holguín|20.56811|-75.02215|0
Cayo Guam|Holguín|20.56667|-74.85|0
Cayo Mambí|Holguín|20.66358|-75.26858|0
Cayo Muñoz|Holguín|20.99739|-76.37204|0
Cayo Naranjo|Holguín|21.09208|-75.85818|0
Cayo Verde|Holguín|21.02812|-75.86868|0
Cayo de Palma|Holguín|20.99237|-76.38961|0
Cazalla Adentro|Holguín|21.04015|-76.26372|0""",
        """Cañada Amarilla|Holguín|20.65916|-75.13293|0
Cañada Ancha|Holguín|20.80547|-76.40627|0
Cañada Honda|Holguín|21.02443|-75.64061|0
Cañada Honda|Holguín|20.99853|-76.05648|0
Cañada Honda Diez y ocho|Holguín|21.00367|-75.6348|0
Cañada Honda Número Dos|Holguín|21.00917|-75.69528|0
Cañada Honda Número Once|Holguín|21.03333|-75.65|0
Cañada Larga|Holguín|20.84453|-76.56478|0
Cañada de Cupeycillo|Holguín|21.09655|-76.17221|0
Cañada de Majagua|Holguín|20.78207|-76.11287|0
Cañada de Majagua La Curva|Holguín|20.78121|-76.13168|0
Cañada de Melones|Holguín|21.0336|-76.45795|0
Cañada de Melones Adentro|Holguín|21.03297|-76.46868|0
Cañadón|Holguín|20.81722|-76.23035|0
Cañadón|Holguín|21.08765|-75.77997|0
Cañamazo|Holguín|20.79703|-76.01845|0
Cañamazo|Holguín|20.58992|-75.08083|0
Cañete|Holguín|20.60816|-74.75316|0
Cebolla Cuatro|Holguín|20.66001|-75.15562|0
Cebolla Ocho|Holguín|20.64541|-75.14167|0
Cedro Enjagüeyado|Holguín|20.92167|-76.53861|0
Ceja de la Palma|Holguín|20.96619|-76.08242|0
Celia Sánchez Manduley|Holguín|20.51979|-76.20474|0
Centeno|Holguín|20.64968|-74.99439|0
Centeno Cuatro|Holguín|20.66502|-75.89462|0
Centeno Tres|Holguín|20.67022|-75.87667|0
Cerro Verde|Holguín|20.95963|-76.27015|0
Certeneja|Holguín|20.82283|-76.29323|0
Certeneja de Güirabo|Holguín|20.84203|-76.32356|0
Ceuta|Holguín|20.83627|-76.05857|0
Charco Hondo|Holguín|20.9721|-76.34904|0
Charco Largo|Holguín|20.86003|-75.97824|0
Charco Prieto|Holguín|20.85179|-76.1385|0
Chavaleta|Holguín|20.65724|-75.66649|0
Choricera|Holguín|20.53166|-76.16395|0
Chorro de Maíta|Holguín|21.08836|-75.81128|0
Cifuentes|Holguín|20.87499|-76.32334|0
Ciruela|Holguín|20.73917|-76.375|0
Cocalito|Holguín|20.61189|-74.77217|0
Cochico|Holguín|21.04492|-75.97114|0
Cohatal|Holguín|20.8571|-76.4688|0
Cojetal|Holguín|20.65105|-75.27002|0
Collazo Cuatro|Holguín|20.65776|-75.33688|0
Collazo Uno|Holguín|20.647|-75.32977|0
Colonia Peralta|Holguín|20.71917|-76.2975|0
Colorado|Holguín|20.61529|-75.70589|0
Colorado|Holguín|20.86701|-76.41717|0
Copán|Holguín|20.76232|-76.6326|0
Corcovado|Holguín|20.62891|-75.67376|0
Cordobán|Holguín|20.61363|-76.04792|0
Corojal|Holguín|20.9466|-76.09824|0
Corral Falso|Holguín|20.8984|-76.02115|0
Corral Falso Adentro|Holguín|20.94497|-76.54744|0
Corralito|Holguín|20.97601|-76.12697|0
Correa|Holguín|20.75443|-76.52809|0
Cortaderas|Holguín|20.91761|-75.8448|0
Corúa|Holguín|20.66667|-75.58333|0
Corúa Número Ocho|Holguín|20.68333|-75.56667|0
Corúa Siete|Holguín|20.67755|-75.58389|0
Cosme|Holguín|20.7188|-75.82893|0
Cotalera|Holguín|20.75778|-76.05111|0
Cristino Naranjo|Holguín|20.74829|-76.37944|0
Cruce Cristino Naranjo|Holguín|20.76068|-76.31937|0
Cruce Cupey|Holguín|20.84523|-76.57729|0
Cruce Cupey Sur|Holguín|20.83976|-76.57695|0
Cruce Dobales|Holguín|20.85589|-76.4859|0
Cruce Falco|Holguín|20.96861|-76.26178|0
Cruce Guacacoa|Holguín|20.858|-76.51257|0
Cruce Guaramanao|Holguín|20.88769|-76.45408|0
Cruce La Anguila|Holguín|20.90139|-76.44998|0
Cruce Maceo|Holguín|20.85741|-76.46544|0
Cruce Mir|Holguín|20.85081|-76.59997|0
Cruce San Andrés|Holguín|20.8654|-76.43621|0
Cruce San Francisco|Holguín|20.69585|-76.1868|0
Cruce el Coco|Holguín|20.87238|-76.33832|0
Crucero Dumois|Holguín|20.81649|-75.79204|0
Cuatro Caminos|Holguín|21.10278|-75.81611|0
Cuatro Caminos|Holguín|20.8706|-76.61656|0
Cuatro Caminos|Holguín|21.01953|-76.13095|0
Cuatro Caminos|Holguín|20.64363|-76.12268|0
Cuatro Caminos|Holguín|20.70294|-75.59392|0
Cuatro Caminos|Holguín|21.04034|-76.37073|0
Cuatro Caminos de San Agustín|Holguín|20.96107|-76.65514|0
Cuatro Caminos de San Juan|Holguín|20.8807|-76.03594|0
Cuatro Lugares|Holguín|20.81191|-76.43089|0
Cuatro Palmas|Holguín|21.06481|-75.88948|0
Cuatro Veredas|Holguín|20.93333|-75.75|0
Cuatro Veredas|Holguín|20.4807|-75.62423|0
Cuatro Veredas de Yaguajay|Holguín|21.10139|-75.79844|0
Cuatrocientas Rosas|Holguín|20.91667|-75.8|0
Cuba Número Dos|Holguín|20.55|-76.21667|0
Cueto|Holguín|20.64855|-75.92967|26527
Cuevita|Holguín|20.93258|-76.09096|0
Cuevita Uno|Holguín|20.93009|-76.11162|0
Cumbanchoa|Holguín|20.78473|-75.94273|0
Cupey|Holguín|20.62103|-74.7837|0
Cupey|Holguín|20.53333|-75.26667|0
Cupey|Holguín|20.75866|-76.56865|0
Cupey|Holguín|20.65478|-75.89|0
Cupey Abajo|Holguín|20.45468|-75.26593|0
Cupey Arriba|Holguín|20.96881|-76.15966|0
Cupey Arriba|Holguín|20.44958|-75.26942|0
Cupey La Zona|Holguín|20.60269|-74.78802|0
Cupeyal|Holguín|20.58928|-75.18873|0
Curva de los Jamaiquinos|Holguín|20.94911|-75.73753|0
Dagame|Holguín|20.91588|-76.01789|0
Dagamito Dos|Holguín|20.84665|-76.65834|0
Dajao|Holguín|20.90061|-76.14839|0
Damián|Holguín|20.88962|-76.40677|0
Deleite|Holguín|20.8266|-75.83664|0
Deleite|Holguín|20.82709|-75.83664|0
Delicia|Holguín|20.81667|-75.83333|0
Delicias|Holguín|21.08333|-76.08333|0
Delicias|Holguín|20.69583|-76.36694|0
Desengaño|Holguín|20.85|-75.98333|0
Diputada|Holguín|20.9082|-75.88544|0
Domínguez|Holguín|20.91777|-76.52742|0
Don Lino|Holguín|21.08246|-75.99574|0
Don Pedro|Holguín|20.77179|-76.08497|0
Doncella|Holguín|20.72356|-75.43939|0
Doncella Cuatro|Holguín|20.72828|-75.44784|0
Donque|Holguín|20.92736|-75.76848|0
Dos Bocas|Holguín|21.06361|-75.86583|0
Dos Bocas|Holguín|20.52366|-76.29883|0
Dos Caminos|Holguín|20.66912|-75.49667|0
Dos Hermanas|Holguín|20.82236|-76.21056|0
Dos Hermanos|Holguín|20.80589|-76.34149|0
Dos Ríos|Holguín|20.90081|-76.30902|0
Duany Cinco|Holguín|20.52767|-75.96438|0
Dumois|Holguín|21.04216|-75.66324|0
Dumois Cinco|Holguín|20.76257|-75.80669|0
Dumos|Holguín|20.82076|-75.77132|0
Durruty|Holguín|21.01217|-75.7349|0
Edecio Pérez|Holguín|20.87663|-76.30614|0
El Aguacate|Holguín|20.6216|-75.1674|0
El Alto|Holguín|20.99468|-75.70785|0
El Alto de los Ángeles|Holguín|20.99781|-75.70488|0
El Alto del Purio|Holguín|20.66698|-75.50234|0
El Cacao|Holguín|20.56667|-75.16667|0
El Cafetal|Holguín|20.66667|-76.11667|0
El Caliche|Holguín|21.07643|-76.09918|0
El Canal|Holguín|20.61667|-75.25|0
El Canal|Holguín|20.73484|-75.55905|0
El Cardón|Holguín|20.72137|-75.67365|0
El Carey|Holguín|20.57376|-75.15046|0
El Cariflaco|Holguín|21.01667|-76.1|0
El Carmen|Holguín|20.48784|-75.26625|0
El Caró|Holguín|20.53866|-75.26641|0
El Catuco|Holguín|21.10694|-76.155|0
El Cayo de Mayabe|Holguín|20.87025|-76.22403|0
El Cañadón|Holguín|20.63333|-76.11667|0
El Cañon|Holguín|20.85|-75.65|0
El Cedrito|Holguín|20.6208|-75.21524|0
El Cedrón|Holguín|20.87746|-76.39868|0
El Cenizo|Holguín|20.91815|-76.1653|0
El Centro Guabasiabo|Holguín|21.00435|-76.34537|0
El Cerro|Holguín|20.93333|-75.86667|0
El Cerro|Holguín|21.02728|-76.3428|0
El Cerrote|Holguín|20.9|-75.9|0
El Chucho|Holguín|20.7|-75.65|0
El Cocal|Holguín|20.63468|-75.69804|0
El Cocal|Holguín|20.75991|-76.58843|0
El Coco|Holguín|21.07861|-75.76861|0
El Coco|Holguín|20.53333|-75.21667|0
El Coco|Holguín|20.85342|-76.34972|0
El Cocuyo|Holguín|20.78333|-75.9|0
El Cojo Pital|Holguín|21.075|-76.43139|0
El Colorado|Holguín|21.03021|-75.65466|0
El Corojal|Holguín|20.94764|-76.08661|0
El Corojo|Holguín|20.63333|-75.96667|0
El Corojo|Holguín|21.05|-76.23333|0
El Corte|Holguín|21.0717|-75.72292|0
El Culebro|Holguín|20.59007|-75.43625|0
El Deseo|Holguín|20.97528|-76.32667|0
El Diecisiete|Holguín|21.0035|-76.2429|0
El Edén|Holguín|20.76222|-76.44944|0
El Embarcadero|Holguín|21.08052|-76.15797|0
El Escorial|Holguín|20.58118|-76.06712|0
El Estado|Holguín|20.53731|-75.1703|0
El Fusil|Holguín|20.95435|-75.7999|0
El Guabino|Holguín|20.92938|-76.39623|0
El Guagüí|Holguín|20.53607|-75.25562|0
El Gual|Holguín|20.76545|-76.20299|0
El Guayabo|Holguín|21.13736|-76.22937|0
El Gurugú|Holguín|20.62234|-75.09734|0
El Guárano|Holguín|20.49559|-75.27302|0
El Güiral|Holguín|20.71808|-76.00233|0
El Japón|Holguín|20.53602|-75.27309|0
El Jiqui|Holguín|21.18923|-76.29776|0
El Jiquí|Holguín|20.85978|-76.58085|0
El Jiquí|Holguín|21.0803|-76.39747|0
El Jiquí Resbalosa|Holguín|21.16258|-76.30604|0
El Jobal|Holguín|21.12995|-76.2224|0
El Jobal|Holguín|20.68712|-76.49517|0
El Jobo|Holguín|20.65603|-75.43495|0
El Jobo|Holguín|21.08718|-75.71955|0
El Jobo de Naranjo Agrio|Holguín|20.4851|-75.28553|0
El Jubal|Holguín|20.56133|-75.86144|0
El Jucarón|Holguín|20.82899|-76.3106|0
El Júcaro|Holguín|20.86806|-75.7025|0
El Lirio|Holguín|20.92094|-76.25468|0
El Macio|Holguín|21.14217|-76.21275|0
El Macío|Holguín|20.80629|-76.20659|0
El Mamey|Holguín|21.03269|-76.10242|0
El Mamoncillo|Holguín|20.75444|-76.19972|0
El Manguito|Holguín|20.75663|-76.07118|0
El Manguito|Holguín|20.78955|-76.65829|0
El Manguito|Holguín|20.54501|-75.98519|0
El Manguito|Holguín|20.91794|-76.00836|0
El Martillo|Holguín|20.96897|-76.48112|0
El Martillo|Holguín|20.96822|-76.48494|0
El Mijial|Holguín|20.87156|-76.14138|0
El Mijial|Holguín|20.49013|-75.25334|0
El Mocho|Holguín|20.93388|-76.09225|0
El Mono|Holguín|20.91163|-75.8339|0
El Monte|Holguín|21.02473|-75.75577|0
El Naranjo|Holguín|21.0232|-76.40559|0
El Negro|Holguín|20.97565|-75.74585|0
El Negro La Loma|Holguín|20.99171|-75.73773|0
El Níspero|Holguín|21.01528|-75.81667|0
El Níspero|Holguín|20.65257|-76.02823|0
El Ocuje|Holguín|21.05694|-75.73361|0
El Padrón|Holguín|21.11596|-76.36832|0
El Palmar de Vallejo|Holguín|20.86667|-75.95|0
El Paradero|Holguín|20.87109|-76.48988|0
El Paso|Holguín|20.77054|-76.43397|0
El Pesquero|Holguín|20.78825|-76.33912|0
El Pesquero Tejeda|Holguín|20.79037|-76.33061|0
El Picado|Holguín|20.59582|-75.14427|0
El Pilón|Holguín|20.65315|-75.63568|0
El Piojillo|Holguín|20.74485|-76.03183|0
El Platanal|Holguín|20.63333|-76.15|0
El Pontón|Holguín|20.94526|-76.63969|0
El Progreso|Holguín|20.50204|-75.18509|0
El Purial|Holguín|20.91432|-76.15337|0
El Purio|Holguín|20.66131|-75.52002|0
El Quemado|Holguín|20.66883|-75.43405|0
El Quemado|Holguín|20.43307|-75.27273|0
El Ramón|Holguín|20.81133|-75.58162|0
El Recreo|Holguín|21.10469|-76.32088|0
El Recreo|Holguín|21.10461|-76.32077|0
El Resbaladero|Holguín|20.98774|-76.14689|0
El Rosal|Holguín|20.79238|-76.58226|0
El Salado|Holguín|21.05217|-75.65596|0
El Salado|Holguín|21.05956|-75.78114|0
El Sao|Holguín|20.79235|-76.64231|0
El Sao|Holguín|21.03821|-76.39139|0
El Silencio|Holguín|20.63864|-76.38697|0
El Sitio|Holguín|20.95|-75.83333|0
El Sitio|Holguín|20.59271|-75.17537|0
El Sitio de la Caridad|Holguín|20.71667|-76.2|0
El Sitio del Guayabal|Holguín|20.85365|-76.15993|0
El Socarreño|Holguín|21.06916|-76.2344|0
El Sopo|Holguín|20.42709|-75.25339|0
El Tamarindo|Holguín|21.06167|-76.28167|0
El Tanque|Holguín|20.55|-76.1|0
El Tejar|Holguín|20.93333|-75.85|0
El Uso|Holguín|21.08475|-76.31105|0
El Vapor|Holguín|21.05|-76.21667|0
El Veinticinco de Tomí|Holguín|20.80072|-76.37958|0
El Yarey|Holguín|21.07472|-76.26|0
El Yarey|Holguín|20.55762|-75.64933|0
El Zanjón|Holguín|20.93941|-76.13804|0
El Zarzal|Holguín|20.75144|-76.27383|0
El Zorral|Holguín|20.88602|-76.37298|0
El Zorral|Holguín|20.66718|-76.17486|0
El Zorral|Holguín|20.9103|-76.66044|0
Embarcadero|Holguín|20.92383|-75.70166|0
Embarcadero de Río Seco|Holguín|21.06715|-75.67554|0
Empalme Preston|Holguín|20.76667|-75.85|0
Entrada Los Alfonsitos|Holguín|21.0524|-76.44598|0
Entrada Presa Güirabo|Holguín|20.83496|-76.3128|0
Entrada a Cayo Baiay|Holguín|21.06723|-76.03112|0
Entrada a Los Cacaos|Holguín|20.59436|-75.11667|0
Entrada de Guagüí|Holguín|20.5474|-75.2545|0
Entrada de la Ayuita|Holguín|20.59654|-75.09202|0
Entronque Guasimita|Holguín|20.70083|-76.12193|0
Entronque Ocujal|Holguín|20.65946|-75.59807|0
Entronque Rey|Holguín|20.83362|-75.96172|0
Ermita|Holguín|20.74778|-76.40722|0
Esterito|Holguín|20.94106|-75.77927|0
Estero|Holguín|21.08417|-75.93611|0
Esterón|Holguín|20.7|-75.25|0
Estrada|Holguín|20.66069|-76.20917|0
Faja de Millo|Holguín|20.72782|-75.92513|0
Farallones|Holguín|20.50989|-75.00577|0
Felicia|Holguín|20.57763|-76.1528|0
Felton|Holguín|20.73306|-75.59637|0
Feria Cinco|Holguín|20.77438|-75.88218|0
Fidelidad|Holguín|20.73058|-76.32981|0
Filipina|Holguín|21.05139|-75.77528|0
Flora|Holguín|20.74944|-76.45694|0
Flora|Holguín|20.52317|-76.15005|0
Flores|Holguín|20.93436|-75.82633|0
Floro Pérez|Holguín|21.02178|-76.23445|0
Franco|Holguín|20.64432|-75.67224|0
Fray Benito|Holguín|21.03887|-76.05789|0
Fuentes|Holguín|20.74611|-76.49806|0
García|Holguín|20.67694|-76.43306|0
Garriga|Holguín|20.70063|-75.42409|0
Georgina|Holguín|20.93333|-75.81667|0
Gibara|Holguín|21.10982|-76.13031|27603
Godínez|Holguín|20.98501|-75.59565|0
Gran Almirante|Holguín|21.1|-76.08333|0
Granadillo|Holguín|20.78379|-75.80691|0
Guabasiabito|Holguín|21.00482|-76.3683|0
Guabasiabo|Holguín|21.00275|-76.3606|0
Guabineyón|Holguín|21.07111|-76.30583|0
Guabineyón|Holguín|20.91623|-76.13813|0
Guabineyón Arriba|Holguín|20.91282|-76.12057|0
Guabino Adentro|Holguín|20.93671|-76.40753|0
Guairajal|Holguín|20.60747|-75.69423|0
Guajabalito|Holguín|20.94198|-76.27523|0
Guajaca Tres|Holguín|20.69338|-75.19261|0
Guajaca Uno|Holguín|20.70472|-75.22483|0
Guamuta|Holguín|20.58142|-75.81934|0
Guamuta Bitirí|Holguín|20.57887|-75.83704|0
Guanina|Holguín|20.71946|-75.67349|0
Guanina Arriba|Holguín|20.68119|-75.67325|0
Guanina Núñez|Holguín|20.69975|-75.67275|0
Guano|Holguín|21.05|-75.8|0
Guantanamito|Holguín|20.47825|-75.66796|0
Guaramanao|Holguín|20.89258|-76.48679|0
Guaramanao Norte|Holguín|20.89332|-76.45368|0
Guardalavaca|Holguín|21.121|-75.83404|0
Guardalavaca|Holguín|21.12|-75.83389|0
Guardarraya|Holguín|21.09981|-76.33104|0
Guaro|Holguín|20.67034|-75.77694|0
Guaro Arriba|Holguín|20.63333|-75.8|0
Guaro Cinco Adentro|Holguín|20.64049|-75.76697|0
Guaro Tres|Holguín|20.65146|-75.77272|0
Guasimita Dos|Holguín|20.70024|-76.14962|0
Guatemala|Holguín|20.7533|-75.65048|0
Guayabal Uno|Holguín|20.85485|-76.1896|0
Guayabo|Holguín|20.53333|-75.21667|0
Guayabo|Holguín|20.88333|-76.63333|0
Guayabo|Holguín|20.87985|-76.55779|0
Guayabo|Holguín|20.62805|-75.68571|0
Guayacán|Holguín|20.87167|-76.57167|0
Guayacán|Holguín|20.97884|-76.23853|0
Guerrero|Holguín|20.97278|-75.70169|0
Guerrita|Holguín|20.65906|-75.64738|0
Guiral|Holguín|20.68333|-75.96667|0
Gustavo|Holguín|20.94444|-76.28583|0
Güira|Holguín|20.7|-75.9|0
Güira del Pesquero|Holguín|20.81123|-76.32514|0
Güirabito|Holguín|20.82823|-76.26355|0
Güirabo|Holguín|20.83226|-76.30846|0
Güiros|Holguín|20.55|-75.28333|0
Haticos|Holguín|20.87139|-76.41722|0
Haticos Dos|Holguín|20.83201|-76.11676|0
Hato Viejo|Holguín|20.93961|-76.18568|0
Hermenegildo|Holguín|20.85916|-75.65382|0
Hermosa|Holguín|21.06083|-76.27778|0
Herrera|Holguín|20.74661|-75.85196|0
Herrera Cuatro|Holguín|20.81948|-75.92063|0
Herrera Tres|Holguín|20.82736|-75.93035|0
Hicacos|Holguín|20.71228|-76.04403|0
Hojas Anchas|Holguín|20.86523|-75.90775|0
Holguín|Holguín|20.88722|-76.26306|319102
Iberia|Holguín|21.03218|-76.21689|0
Idelisa|Holguín|20.86139|-76.22417|0
Indio Uno|Holguín|20.53835|-76.08806|0
Irene|Holguín|20.85691|-76.61763|0
Italiana|Holguín|20.91701|-75.79367|0
Jagüey|Holguín|20.87083|-76.22972|0
Jagüey|Holguín|20.55932|-75.22414|0
Jagüeyes|Holguín|20.98333|-75.68333|0
Jagüeyes|Holguín|20.63333|-75.95|0
Jagüeyes|Holguín|20.88235|-76.66441|0
Jagüeyes|Holguín|21.08953|-75.91691|0
Jagüeyes Cinco|Holguín|20.96246|-75.6977|0
Jagüeyes Tres|Holguín|20.95307|-75.69953|0
Jagüeyes de Mulas|Holguín|20.9966|-75.6719|0
Jagüeyes de Puerto Rico|Holguín|20.96479|-75.65852|0
Janata|Holguín|20.95382|-76.48047|0
Jandinga|Holguín|21.03333|-76.21667|0
Janes|Holguín|21.05235|-75.89615|0
Jaraguá|Holguín|20.42227|-74.84246|0
Jesús María|Holguín|20.92918|-76.26412|0
Jesús María|Holguín|20.78461|-76.29619|0
Jicotea|Holguín|20.96893|-76.03117|0
Jicotea|Holguín|20.67272|-75.78904|0
Jicotea Arriba|Holguín|20.52933|-75.62337|0
Jobabo|Holguín|20.96917|-76.29944|17804
Jobal|Holguín|20.95436|-75.90986|0
Jobo|Holguín|20.56667|-75.23333|0
Jobo Santo|Holguín|20.78611|-76.47028|0
José Fernández Rodríguez|Holguín|20.98333|-75.86667|0
José Mercerón|Holguín|20.87782|-76.4429|0
Juan Cantares|Holguín|21.03859|-76.02532|0
Juan Díaz Dos|Holguín|20.69507|-75.73784|0
Juan Díaz Uno|Holguín|20.6832|-75.73612|0
Juan Piedra Abajo|Holguín|20.61655|-75.80515|0
Juan Vicente|Holguín|20.67136|-75.71753|0
Juan Vicente|Holguín|20.67346|-75.71889|0
Juan Vicente Cinco|Holguín|20.63281|-75.72286|0
Juan Vicente Cuatro|Holguín|20.64407|-75.71688|0
Jucaral|Holguín|21.0623|-76.05747|0
Jucaral|Holguín|20.82139|-76.1975|0
Jucaral|Holguín|20.62771|-75.00967|0
Jucaral|Holguín|20.98979|-75.77025|0
Julia|Holguín|20.70066|-75.927|0
Juliana Tres|Holguín|20.63575|-75.82053|0
Juliana Uno|Holguín|20.66157|-75.82074|0
Junta|Holguín|20.68351|-75.79486|0
Junucún|Holguín|21.00595|-76.04747|0
Jururú|Holguín|21.1|-76.08333|0
Júcaro|Holguín|20.49917|-76.11607|0
Júcaro|Holguín|20.49909|-76.1161|0
Júcaro Dos|Holguín|20.79124|-75.94781|0
Kilómetro Veintisiete|Holguín|20.666|-75.81343|0
Kilómetro Veintiséis|Holguín|20.67359|-75.80313|0
La Aduana|Holguín|20.85282|-76.43398|0
La Aguada|Holguín|20.87328|-76.1089|0
La Aguada|Holguín|20.78874|-76.21105|0
La Aguada Dos|Holguín|21.07131|-76.3432|0
La Aguada Nueva|Holguín|21.06591|-76.32549|0
La Aguada de Melilla|Holguín|20.88683|-76.15003|0
La Alegría|Holguín|20.86735|-76.6502|0
La Alegría|Holguín|20.61131|-76.09454|0
La Alegría|Holguín|21.04619|-75.94583|0
La Algarroba|Holguín|20.94486|-76.18016|0
La Algarroba|Holguín|20.85464|-76.52451|0
La Amelia|Holguín|21.02383|-75.67236|0
La Anacahuita|Holguín|20.93843|-76.59665|0
La Anguila|Holguín|20.88941|-76.43467|0
La Anita|Holguín|21.01053|-75.69156|0
La Asturiana|Holguín|20.95411|-76.64848|0
La Aurora|Holguín|21.06889|-76.32083|0
La Ayuita|Holguín|20.56383|-75.09813|0
La Ayúa|Holguín|20.62611|-75.78426|0
La Ayúa|Holguín|20.65183|-75.39902|0
La Barrigona|Holguín|20.8164|-76.19902|0
La Bayoneta|Holguín|21.05701|-76.3726|0
La Brasa|Holguín|20.97316|-75.79392|0
La Breñosa|Holguín|20.93631|-76.41781|0
La Caimana|Holguín|20.75767|-76.01423|0
La Cana|Holguín|20.84855|-75.86167|0
La Canela|Holguín|21.07253|-75.86585|0
La Canoa|Holguín|21.03986|-75.78428|0
La Canoa|Holguín|20.63333|-76.11667|0
La Canoa|Holguín|20.51265|-75.24718|0
La Caoba|Holguín|20.97174|-76.42612|0
La Caridad|Holguín|21.03132|-76.12735|0
La Caridad|Holguín|20.85835|-76.53505|0
La Caridad|Holguín|20.71943|-76.19356|0
La Caridad|Holguín|21.03123|-76.12851|0
La Caridad|Holguín|20.55779|-75.17378|0
La Caridad de Bariay|Holguín|21.0163|-75.95559|0
La Caridad de Cañada Honda|Holguín|20.88278|-76.68811|0
La Catalina|Holguín|20.51817|-75.20955|0
La Ceiba|Holguín|21.0337|-76.22755|0
La Ceiba|Holguín|21.00725|-76.0994|0
La Ceiba|Holguín|20.43333|-75.25|0
La Ceiba|Holguín|21.02389|-75.67278|0
La Ceiba|Holguín|20.65791|-75.65276|0
La Ceiba|Holguín|20.86914|-76.38777|0
La Ceiba|Holguín|20.49238|-76.1177|0
La China|Holguín|20.81191|-75.8616|0
La Chiva|Holguín|20.80885|-75.58091|0
La Chomba|Holguín|21.09728|-76.08488|0
La Concepción|Holguín|20.71933|-76.3434|0
La Conchita|Holguín|20.86401|-76.488|0
La Confianza|Holguín|20.53572|-75.19399|0
La Costa|Holguín|20.67707|-75.14396|0
La Cuaba|Holguín|20.82745|-76.20023|0
La Cuaba|Holguín|21.03594|-76.15431|0
La Cuchilla|Holguín|20.6|-75.16667|0
La Cuchilla|Holguín|20.66266|-76.09224|0
La Cuchilla|Holguín|20.84631|-75.71281|0
La Cuchilla|Holguín|20.82571|-76.69438|0
La Cueva|Holguín|20.56907|-75.29514|0
La Curva de Centeno|Holguín|20.63026|-75.0186|0
La Dalia|Holguín|20.97503|-75.80235|0
La Demajagua|Holguín|21.00591|-76.20842|0
La Demajagua|Holguín|20.70754|-76.64379|0
La Deseada|Holguín|20.51667|-75.63333|0
La Enramada|Holguín|21.11069|-76.35974|0
La Entrada|Holguín|21.02327|-76.44911|0
La Entrada|Holguín|20.91278|-76.20667|0
La Entrada|Holguín|20.93725|-76.10959|0
La Entrada de Sao Arriba|Holguín|20.91603|-76.20618|0
La Escondida|Holguín|20.98333|-75.68333|0
La Escondida|Holguín|20.88333|-75.93333|0
La Escondida|Holguín|20.90635|-76.16832|0
La Escondida|Holguín|21.04496|-75.95048|0
La Escondida|Holguín|20.91456|-75.86226|0
La Escondida de Purnio|Holguín|20.96995|-76.37038|0
La Esperanza|Holguín|21.05|-76.1|0
La Esperanza|Holguín|20.86806|-76.17417|0
La Esperanza|Holguín|20.6936|-76.00602|0
La Esperanza|Holguín|20.69551|-76.02854|0
La Esquina|Holguín|20.87172|-76.4166|0
La Estrella|Holguín|20.77724|-76.03459|0
La Fe|Holguín|20.99888|-76.07204|0
La Fe|Holguín|20.98722|-76.45713|0
La Flor|Holguín|20.86|-76.09583|0
La Flor|Holguín|20.86175|-76.14869|0
La Florida|Holguín|21.0111|-76.45972|0
La Fortuna|Holguín|20.67192|-76.50054|0
La Galera|Holguín|21.09978|-76.35547|0
La Galera|Holguín|21.09556|-76.35472|0
La Gegira|Holguín|21.12214|-76.2821|0
La Gloria|Holguín|21.05778|-76.31917|0
La Gloria|Holguín|20.98243|-75.94946|0
La Gloria|Holguín|20.73719|-76.31861|0
La Gloria Uno|Holguín|20.57446|-76.00951|0
La Granja|Holguín|20.7|-75.66667|0
La Granja|Holguín|21.07448|-76.28359|0
La Guanábana|Holguín|20.91212|-76.30253|0
La Guinea|Holguín|20.64062|-76.32061|0
La Guásima|Holguín|21.02747|-76.1725|0
La Güira|Holguín|20.60191|-75.96657|0
La Güira|Holguín|20.82154|-76.33395|0
La Güira|Holguín|20.99869|-76.2532|0
La Güira|Holguín|20.86781|-76.03243|0
La Güira|Holguín|20.59235|-75.36056|0
La Güira Wilson|Holguín|20.81468|-76.35241|0
La Güira de Arroyo Seco|Holguín|20.45431|-75.67912|0
La Herradura|Holguín|20.6658|-75.65078|0
La Hoyeta|Holguín|21.07452|-76.27044|0
La Hoyeta|Holguín|21.04298|-76.42056|0
La Hoyeta Cruce Camino|Holguín|21.03703|-76.42083|0
La Isla|Holguín|20.71861|-76.41083|0
La Italiana|Holguín|20.64979|-75.54348|0
La Jatía|Holguín|21.01018|-76.17957|0
La Juba|Holguín|20.89278|-76.08861|0
La Juba|Holguín|21.0463|-75.73902|0
La Julia|Holguín|20.93333|-75.88333|0
La Julia|Holguín|20.61072|-76.38224|0
La Jíquima|Holguín|20.92995|-76.5402|0
La Levisa|Holguín|20.77387|-76.05332|0
La Ligera|Holguín|21.05745|-76.13198|0
La Lima|Holguín|21.06667|-76.2|0
La Lima|Holguín|21.00938|-76.08068|0
La Lima|Holguín|20.98333|-76.06667|0
La Lima|Holguín|20.99281|-75.80598|0
La Loma|Holguín|20.95073|-76.48357|0
La Loma|Holguín|20.90749|-76.40638|0
La Lucha|Holguín|21.05003|-75.76648|0
La Luisa|Holguín|20.8327|-75.95406|0
La Macagua Adentro|Holguín|20.83361|-76.16943|0
La Macagua de Güirabo|Holguín|20.8301|-76.14322|0
La Magdalena|Holguín|20.5|-75.21667|0
La Magdalena|Holguín|20.63065|-76.08046|0
La Manciega|Holguín|21.05468|-76.46671|0
La Margarita|Holguín|20.5905|-75.23622|0
La Melba|Holguín|20.44026|-74.81026|0
La Mina|Holguín|20.81742|-76.13414|0
La Monja|Holguín|20.8965|-76.47322|0
La Montería|Holguín|20.82061|-76.49097|0
La Mora|Holguín|20.44905|-75.70519|0
La Mula|Holguín|21.05694|-76.36278|0
La Mula|Holguín|21.05901|-75.98984|0
La Mula|Holguín|20.93849|-76.43528|0
La Naza|Holguín|21.08105|-76.29842|0
La Naza|Holguín|20.42866|-74.82194|0
La Niña|Holguín|20.78333|-75.93333|0
La Pajilla|Holguín|20.98712|-76.44554|0
La Palma|Holguín|20.94675|-76.09828|0
La Palma|Holguín|20.8909|-76.63518|0
La Palmita|Holguín|20.96667|-76.05|0
La Palmona|Holguín|20.92598|-76.08855|0
La Pasa de Macabí|Holguín|20.91218|-75.74417|0
La Pata|Holguín|20.6001|-76.25551|0
La Penda|Holguín|20.55|-75.15|0
La Perrera|Holguín|20.55782|-75.17425|0
La Piedra|Holguín|20.76188|-76.65162|0
La Piedra|Holguín|20.76203|-76.65165|0
La Playa|Holguín|21.048|-76.09788|0
La Plazuela|Holguín|20.56667|-75.25|0
La Pobreza|Holguín|20.5|-75.16667|0
La Púa|Holguín|21.11712|-76.31107|0
La Rambla|Holguín|20.68333|-75.65|0
La Redonda|Holguín|20.66111|-76.0654|0
La Represa|Holguín|21.06194|-76.30111|0
La Represa|Holguín|20.99203|-76.31094|0
La Represa de Camazán|Holguín|20.72639|-76.14504|0
La Resbalosa|Holguín|21.1628|-76.30573|0
La Rioja|Holguín|20.75944|-76.58917|0
La Rosa|Holguín|20.91859|-75.86034|0
La Rufina|Holguín|20.72122|-76.4084|0
La Sierra|Holguín|21.00541|-75.86441|0
La Sierra|Holguín|21.00607|-75.86395|0
La Sirena|Holguín|21.01902|-76.20277|0
La Torcaza|Holguín|20.92093|-76.49726|0
La Trocha|Holguín|20.84265|-76.18234|0
La Trocha|Holguín|20.82311|-75.98693|0
La Unión|Holguín|20.55|-75.23333|0
La Unión|Holguín|20.78333|-75.91667|0
La Uvilla|Holguín|21.03931|-75.84241|0
La Vega|Holguín|21.00389|-75.66667|0
La Vega|Holguín|20.96831|-76.42006|0
La Vega|Holguín|20.88326|-75.88636|0
La Vega de Junucún|Holguín|21.02802|-76.03207|0
La Vega del Pasón|Holguín|20.79322|-76.27732|0
La Veguita|Holguín|20.62833|-74.92066|0
La Veguita|Holguín|20.81898|-76.26388|0
La Veguita|Holguín|20.41404|-75.26128|0
La Veguita|Holguín|20.92162|-76.17396|0
La Verbena|Holguín|21.05471|-75.921|0
La Vereda|Holguín|21.01729|-76.07711|0
La Victoria|Holguín|20.78303|-76.4389|0
La Vigía|Holguín|21.06606|-76.17274|0
La Virginia|Holguín|20.57011|-76.16613|0
La Virginia|Holguín|20.92556|-76.59758|0
La Viuda|Holguín|21.01412|-76.02219|0
La Viuda|Holguín|21.01419|-76.02217|0
La Yaba|Holguín|20.88664|-76.3436|0
La Yabita|Holguín|20.90458|-76.27378|0
La Yaya|Holguín|21.09303|-76.22988|0
La Yaya|Holguín|20.68|-75.66582|0
La Yúa|Holguín|20.88312|-75.87076|0
Laguna Blanca|Holguín|21.17732|-76.19777|0
Laguna del Agua|Holguín|20.6176|-75.22924|0
Lajas|Holguín|20.53021|-75.62863|0
Lajitas|Holguín|20.94098|-75.6778|0
Lanero|Holguín|20.97338|-76.2769|0
Las Barías|Holguín|20.86352|-76.65159|0
Las Barías Centro|Holguín|20.86805|-76.65441|0
Las Biajacas|Holguín|20.87911|-76.18113|0
Las Cabañas|Holguín|20.89749|-76.39279|0
Las Calabazas|Holguín|20.85868|-76.52158|0
Las Caobas|Holguín|21.13874|-76.1822|0
Las Casimbas|Holguín|20.84761|-76.58948|0
Las Cruces|Holguín|21.03667|-76.275|0
Las Cruces|Holguín|20.95913|-76.34473|0
Las Cruces Dos|Holguín|20.70611|-76.63218|0
Las Cruces de Purnio|Holguín|20.97134|-76.36116|0
Las Cuarenta|Holguín|20.56025|-76.16191|0
Las Cuarentas|Holguín|21.10149|-75.73903|0
Las Cuatrocientas|Holguín|20.52953|-75.89501|0
Las Cuevas de Ojos de Agua|Holguín|20.96189|-76.36277|0
Las Cuevas de Purnio|Holguín|20.9393|-76.3444|0
Las Delicias|Holguín|20.69528|-76.48694|0
Las Delicias|Holguín|20.93676|-76.62675|0
Las Delicias|Holguín|20.55884|-76.14303|0
Las Guásimas|Holguín|20.91828|-76.68336|0
Las Lajas|Holguín|21.04566|-75.79082|0
Las Lajas|Holguín|20.88822|-76.60794|0
Las Mantecas|Holguín|20.83048|-76.64832|0
Las Margaritas|Holguín|20.86919|-76.07355|0
Las Martinas|Holguín|20.67935|-76.06444|0
Las Marías|Holguín|21.01773|-75.75441|0
Las Marías|Holguín|20.66217|-76.15012|0
Las Marías|Holguín|21.0368|-76.16016|0
Las Marías|Holguín|20.86427|-76.17996|0
Las Marías Adentro|Holguín|20.87199|-76.1799|0
Las Minas|Holguín|20.85|-76.20194|0
Las Minas de Melones|Holguín|20.95228|-76.06758|0
Las Minas de Pinares|Holguín|20.56559|-75.71385|0
Las Mulas|Holguín|21.06667|-76.35|0
Las Mulas|Holguín|21.03333|-75.66667|0
Las Playas|Holguín|21.09425|-75.74547|0
Las Ánimas|Holguín|20.50831|-75.21396|0
Latur|Holguín|20.72906|-76.51537|0
Laura|Holguín|20.77405|-76.39801|0
Lazo Tres|Holguín|20.80995|-75.89473|0
Lazo Uno|Holguín|20.80791|-75.90633|0
Ledea|Holguín|20.74889|-76.44583|0
Lengua de Tierra|Holguín|20.81667|-75.76667|0
Leopoldo Rey Sampayo|Holguín|20.69341|-75.60936|0
Levisa|Holguín|20.66033|-75.54009|0
Levisita|Holguín|20.66233|-75.53233|0
Lewinston Tres|Holguín|20.67637|-76.28477|0
Lewiston|Holguín|20.70222|-76.27806|0
Limoncito|Holguín|20.6|-75.43333|0
Limoncito|Holguín|20.63794|-76.50003|0
Limones|Holguín|20.71667|-75.48333|0
Limones|Holguín|21.04712|-76.28387|0
Limpio Chiquito|Holguín|20.67456|-76.39227|0
Limpio Grande|Holguín|20.66055|-76.40021|0
Limpio de Cañadón|Holguín|21.06456|-75.77953|0
Limpio del Toro|Holguín|20.6911|-76.64382|0
Lindero|Holguín|20.9306|-76.13469|0
Lindero|Holguín|21.07117|-75.79525|0
Lindero|Holguín|21.0361|-76.08261|0
Lindero|Holguín|21.03625|-76.08237|0
Lindero|Holguín|20.92944|-76.14028|0
Lindero|Holguín|20.52959|-75.2368|0
Lindero Cruz|Holguín|20.92791|-76.11224|0
Llarey|Holguín|20.70195|-75.59673|0
Loma Alta|Holguín|20.93333|-75.86667|0
Loma Baitiquirí|Holguín|20.83993|-76.29932|0
Loma Blanca|Holguín|20.95313|-76.44942|0
Loma Blanca|Holguín|20.9982|-76.31255|0
Loma Blanca|Holguín|20.62152|-76.08439|0
Loma Blanca|Holguín|20.6629|-75.25004|0
Loma Blanca La Esperanza|Holguín|20.93786|-76.45308|0
Loma Don Justo|Holguín|21.08229|-75.7541|0
Loma Redonda|Holguín|20.57502|-76.00916|0
Loma de Almiquí|Holguín|21.05232|-76.39003|0
Loma de Cué|Holguín|21.06606|-76.36465|0
Loma de Pilón|Holguín|20.9|-75.8|0
Loma del Cedro|Holguín|21.03666|-76.14449|0
Loma del Cura|Holguín|21.06456|-76.15036|0
Loma del Muerto|Holguín|20.89078|-76.63667|0
Loma del Purio|Holguín|21.03882|-76.4455|0
Loma la Yuca|Holguín|20.95867|-75.81946|0
Lomo Grande|Holguín|20.66667|-75.6|0
Loreto|Holguín|20.80139|-76.52152|0
Los Aguaceros|Holguín|20.96638|-75.84356|0
Los Aites|Holguín|20.75214|-76.19991|0
Los Aites|Holguín|21.03238|-76.38773|0
Los Ajíes|Holguín|20.85|-75.95|0
Los Ajíes|Holguín|20.88592|-75.93831|0
Los Alfonsitos|Holguín|21.03997|-76.43854|0
Los Alfonsos|Holguín|21.05499|-76.46618|0
Los Almácigos|Holguín|20.85312|-76.5485|0
Los Almácigos Adentro|Holguín|20.84838|-76.55462|0
Los Altos|Holguín|21.12393|-76.14801|0
Los Altos La Aguada|Holguín|21.13219|-76.16735|0
Los Arroyos|Holguín|20.81948|-76.52151|0
Los Arroyos|Holguín|20.84121|-76.51641|0
Los Asientos|Holguín|21.08664|-76.37176|0
Los Bajos|Holguín|21.10355|-76.07808|0
Los Berros|Holguín|20.96828|-75.82933|0
Los Calderos|Holguín|20.6|-75.15|0
Los Camarones|Holguín|20.92178|-76.26277|0
Los Canarreos|Holguín|20.47319|-75.23315|0
Los Carrió|Holguín|21.04186|-76.46706|0
Los Cañones|Holguín|21.22894|-76.2822|0
Los Chivos|Holguín|20.5758|-75.22347|0
Los Cocos|Holguín|21.01281|-76.03469|0
Los Cocos|Holguín|21.15966|-76.14809|0
Los Corrales|Holguín|20.61979|-76.4809|0
Los Corrales|Holguín|20.63605|-75.39256|0
Los Dagamitos|Holguín|20.83175|-76.66032|0
Los Gallitos|Holguín|20.60076|-74.76878|0
Los González|Holguín|20.8458|-76.20589|0
Los Granadillos|Holguín|20.50811|-75.28244|0
Los Guayos|Holguín|20.68881|-75.63965|0
Los Guineos|Holguín|20.55|-75.1|0
Los Güiros|Holguín|20.61667|-75.1|0
Los Güiros|Holguín|21.04486|-76.33276|0
Los Güiros|Holguín|20.48694|-75.39653|0
Los Haticos|Holguín|21.07011|-75.67637|0
Los Haticos|Holguín|20.82934|-76.11476|0
Los Haticos|Holguín|21.05369|-76.25|0
Los Haticos Adentro|Holguín|21.05531|-76.25726|0
Los Haticos del Purial|Holguín|20.83678|-76.12507|0
Los Hoyos|Holguín|21.11247|-76.15376|0
Los Indios|Holguín|20.60376|-75.07771|0
Los Indios de La Caridad|Holguín|20.57539|-75.17479|0
Los Itabos|Holguín|20.86559|-76.59738|0
Los Janeros|Holguín|20.46849|-75.62439|0
Los Janeros|Holguín|20.47129|-75.64095|0
Los Jobos|Holguín|20.74768|-76.16738|0
Los Jobos|Holguín|20.58942|-76.21257|0
Los Jobos|Holguín|20.89158|-76.10587|0
Los Lecheritos|Holguín|20.82251|-76.40049|0
Los Mamoncillos|Holguín|20.84141|-75.72001|0
Los Mangos|Holguín|20.65|-74.93333|0
Los Mineros|Holguín|20.99538|-76.18996|0
Los Mineros|Holguín|21.0113|-76.00592|0
Los Moscones|Holguín|20.81732|-76.62788|0
Los Moscones|Holguín|20.81709|-76.62032|0
Los Méndez|Holguín|21.03093|-76.24077|0
Los Negritos|Holguín|20.88858|-75.81058|0
Los Negritos|Holguín|20.66667|-75.21667|0
Los Nicos|Holguín|20.76796|-76.49185|0
Los Novillos|Holguín|20.9|-75.95|0
Los Pajaritos|Holguín|21.12057|-76.29656|0
Los Palacios|Holguín|20.6401|-76.05422|0
Los Palacios|Holguín|20.89202|-75.97713|0
Los Pasos|Holguín|20.926|-76.16729|0
Los Pasos|Holguín|20.96415|-75.78504|0
Los Pilones|Holguín|20.86667|-75.78333|0
Los Pinos|Holguín|21.05|-76.06667|0
Los Pinos|Holguín|20.89119|-75.81995|0
Los Pinos|Holguín|21.01779|-76.22674|0
Los Pinos|Holguín|21.02192|-75.98368|0
Los Pinos de Retrete|Holguín|21.01532|-75.80612|0
Los Platanillos|Holguín|20.68333|-75.75|0
Los Plátanos|Holguín|20.61876|-75.37304|0
Los Pocitos|Holguín|21.04025|-75.63902|0
Los Pocitos|Holguín|21.04047|-75.6389|0
Los Pérez|Holguín|21.05052|-76.07791|0
Los Ranchos|Holguín|20.98824|-76.0747|0
Los Ricardos|Holguín|21.05177|-75.73783|0
Los Riscos|Holguín|21.05588|-75.81092|0
Los Sitios|Holguín|20.96558|-76.38795|0
Los Tibes|Holguín|20.95057|-76.14091|0
Los Tibes|Holguín|20.48837|-75.63565|0
Los Yuyos|Holguín|20.58241|-75.21966|0
Los Ángeles|Holguín|20.78694|-76.34083|0
Los Ángeles|Holguín|21.00812|-75.71169|0
Los Ángeles|Holguín|20.93827|-76.49708|0
Los Ángeles|Holguín|20.74372|-76.65205|0
Loynaz Hechevarría|Holguín|20.56815|-75.94179|0
Lucrecia|Holguín|21.02065|-75.62644|0
Lucrecia Número Cuatro|Holguín|21.01667|-75.61667|0
Macabí|Holguín|20.9064|-75.72625|0
Macío|Holguín|20.75|-75.98333|0
Madamas|Holguín|20.84125|-75.97643|0
Madre Vieja|Holguín|20.46551|-75.2434|0
Madre del Agua|Holguín|21.02083|-75.75806|0
Magueyal|Holguín|20.82081|-76.45346|0
Magueyal|Holguín|20.60092|-75.1286|0
Maibio|Holguín|20.72967|-76.56978|0
Maja|Holguín|20.56667|-75.35|0
Mala Noche|Holguín|20.73452|-76.65631|0
Mamey|Holguín|20.96667|-76.2|0
Manacal Cinco|Holguín|20.64039|-75.78702|0
Manacal Dos|Holguín|20.66292|-75.78926|0
Manacal Seis|Holguín|20.63786|-75.79372|0
Manacas|Holguín|20.60661|-75.32803|0
Manacas|Holguín|20.60614|-75.17915|0
Managua|Holguín|20.86162|-76.41615|0
Managuaco|Holguín|20.9925|-76.28135|0
Manantiales|Holguín|20.87994|-76.53093|0
Manantiales|Holguín|21.05717|-76.41049|0
Manantialito|Holguín|20.73215|-76.0638|0
Mandinga|Holguín|20.63396|-75.53702|0
Manglito|Holguín|20.68978|-75.65449|0
Mango de Corazón|Holguín|20.46355|-75.92135|0
Manguito Abajo|Holguín|20.61984|-75.42919|0
Manteca|Holguín|20.7|-75.7|0
Marcané Uno|Holguín|20.56055|-75.95447|0
Margarita|Holguín|20.85967|-76.05392|0
Marieta Dos|Holguín|20.58834|-75.20471|0
Marieta Tres|Holguín|20.59378|-75.19361|0
Marieta Uno|Holguín|20.60319|-75.22012|0
Matatoro|Holguín|20.91691|-76.34912|0
Mateo Sánchez|Holguín|20.67253|-75.65954|0
Matías|Holguín|20.58573|-76.01281|0
Mayabe Uno|Holguín|20.85004|-76.19264|0
Mayabel|Holguín|20.8529|-76.22595|0
Mayarí|Holguín|20.6552|-75.67923|0
Mayorquín|Holguín|21.09926|-76.37316|0
Media Luna|Holguín|20.89304|-76.02834|0
Mejías|Holguín|20.62728|-76.02261|0
Mejías|Holguín|20.73076|-75.89512|0
Mejías Cuatro|Holguín|20.75305|-75.90086|0
Melena|Holguín|20.63637|-75.11058|0
Melilla|Holguín|21.07802|-75.91541|0
Melilla|Holguín|20.8|-75.58333|0
Melones|Holguín|20.96161|-76.04315|0
Melones|Holguín|20.95228|-76.06758|0
Mensura|Holguín|20.48709|-75.7893|0
Miguel Apolinario|Holguín|20.55296|-75.23841|0
Miguel de Medio|Holguín|20.54883|-75.25465|0
Mijial|Holguín|20.64931|-76.05892|0
Mijialito|Holguín|20.49618|-75.24295|0
Mina Seca|Holguín|20.81253|-76.14496|0
Minas de Camazán|Holguín|20.80204|-76.10669|0
Minas de Sabanilla|Holguín|20.93828|-76.37767|0
Mir|Holguín|20.78105|-76.63459|0
Miraflores|Holguín|20.65297|-75.24147|0
Miramar|Holguín|21.07522|-75.98484|0
Miramontes|Holguín|20.73685|-76.17928|0
Moa|Holguín|20.65776|-74.95075|92852
Molasses|Holguín|20.66667|-75.33333|0
Monte Alto|Holguín|20.72824|-76.63298|0
Monte Feria|Holguín|20.77891|-75.86298|0
Monte Frío|Holguín|20.5973|-76.02229|0
Monte Oscuro|Holguín|21.11442|-76.33451|0
Monte Verde|Holguín|20.6248|-75.70563|0
Montes de Oca|Holguín|20.78581|-76.60492|0
Montoto|Holguín|20.74806|-76.38083|0
Morones|Holguín|20.41041|-75.27744|0
Mucaral|Holguín|20.53333|-75.26667|0
Mula Dos|Holguín|20.62084|-75.83045|0
Mulas|Holguín|20.94278|-75.67667|0
Mulas|Holguín|21.01181|-75.65495|0
Mulet|Holguín|20.71356|-76.49868|0
México|Holguín|20.76083|-76.5764|0
Mícara|Holguín|20.62301|-75.26094|0
Naranjal|Holguín|20.64932|-76.40657|0
Naranjo|Holguín|20.52429|-75.88113|0
Naranjo|Holguín|20.96295|-76.55979|0
Naranjo Agrio|Holguín|20.46528|-75.29208|0
Naranjo Dos|Holguín|20.83545|-75.87063|0
Naranjo Dulce|Holguín|20.47198|-75.18434|0
Naranjo Once|Holguín|20.86243|-75.9217|0
Naranjo Siete|Holguín|20.85456|-75.91366|0
Nicanor|Holguín|20.84807|-76.02331|0
Nuevo Llano|Holguín|20.7856|-76.38265|0
Nuevo Mundo|Holguín|20.9|-75.88333|0
Nícaro-Levisa|Holguín|20.68964|-75.54379|0
Ochoa|Holguín|21.00624|-75.79385|0
Ocuje|Holguín|20.79042|-76.41234|0
Ojo de Agua|Holguín|21.07479|-76.05156|0
Ojo de Agua|Holguín|20.95209|-76.15953|0
Ojo de Agua|Holguín|20.88333|-75.9|0
Ojo de Agua|Holguín|20.94376|-76.58603|0
Ojo de Agua|Holguín|20.64106|-75.64649|0
Ojo de Agua de Purnio|Holguín|20.95893|-76.34688|0
Oquendo|Holguín|20.53819|-75.19938|0
Padierne|Holguín|20.80085|-76.68517|0
Paincerias|Holguín|21.01978|-75.59884|0
Palma Criolla|Holguín|20.46964|-75.26496|0
Palma Criolla|Holguín|20.47403|-75.26942|0
Palma Jimagua|Holguín|20.82111|-76.27444|0
Palma la Legua|Holguín|20.58333|-75.2|0
Palmar de Barrederas|Holguín|20.71438|-75.37948|0
Palmarito|Holguín|20.94452|-76.65525|0
Palmarito|Holguín|20.6819|-76.0256|0
Palmarito|Holguín|21.08066|-76.08504|0
Palmarito|Holguín|20.59956|-74.80456|0
Palmarito|Holguín|20.72985|-75.56804|0
Palmarito|Holguín|21.06505|-76.29157|0
Palmarito Dos|Holguín|21.05473|-76.30171|0
Palmarito Kilómetro 41|Holguín|20.66317|-76.0263|0
Palmarito de Arroyo Seco|Holguín|21.04008|-76.40743|0
Palmarito de Dagames|Holguín|20.92267|-76.01298|0
Palmita|Holguín|20.96909|-75.98856|0
Palo de Diablo|Holguín|20.73333|-76.15|0
Pantoja|Holguín|20.87611|-76.30833|0
Paradero de Mula|Holguín|20.97417|-75.70083|0
Parrita|Holguín|20.58369|-76.32913|0
Paso Don Gregorio|Holguín|20.50242|-75.64064|0
Paso de la Vaca|Holguín|20.60838|-75.23878|0
Patterson|Holguín|21.01667|-75.95|0
Paula|Holguín|20.61667|-75.95|0
Pedregal|Holguín|20.84307|-75.81476|0
Pedregoso|Holguín|21.01744|-76.26596|0
Pelua|Holguín|20.6|-75.33333|0
Peluda|Holguín|20.96667|-75.98333|0
Peralta|Holguín|20.74576|-76.33373|0
Perronales|Holguín|20.94148|-76.23467|0
Peña|Holguín|20.82806|-76.345|0
Piedra Gorda|Holguín|20.60385|-75.68956|0
Piedra Picada|Holguín|20.9405|-76.26826|0
Piedra del Indio|Holguín|21.06786|-76.35292|0
Piloncito|Holguín|20.8763|-75.77266|0
Piloto Arriba|Holguín|20.40991|-75.7982|0
Pinares|Holguín|20.50216|-75.78412|0
Pital Adentro|Holguín|21.06009|-76.42981|0
Pital Afuera|Holguín|21.07605|-76.41961|0
Platanillo|Holguín|20.67243|-75.73542|0
Playa Blanca|Holguín|21.08383|-76.00548|0
Playa Juan Vicente|Holguín|20.69478|-75.72786|0
Playa Mejias|Holguín|20.71714|-75.23498|0
Playa Puerto Rico|Holguín|20.94046|-75.61171|0
Playa Yuraguanal|Holguín|21.11645|-75.86193|0
Playa de Morales|Holguín|20.91071|-75.6276|0
Pontezuelo Dos|Holguín|20.55755|-76.00238|0
Potrerillo|Holguín|21.0571|-76.08751|0
Potrerillo|Holguín|20.77056|-76.03944|0
Potrerón|Holguín|20.86613|-76.10806|0
Pozo Blanco|Holguín|20.98346|-75.79786|0
Pozo Viejo|Holguín|20.83275|-76.57667|0
Presidente|Holguín|20.61667|-76.16667|0
Previo|Holguín|20.47947|-75.21073|0
Progreso|Holguín|20.99961|-75.88976|0
Progreso|Holguín|20.99629|-75.8948|0
Providencia|Holguín|20.8|-76.28556|0
Puente Torrenteras|Holguín|20.95|-75.73333|0
Puerto Arturo|Holguín|21.09802|-75.92051|0
Puerto Arturo|Holguín|20.86763|-75.79586|0
Puerto Limón|Holguín|21.04571|-76.23005|0
Puerto Vita|Holguín|21.07264|-75.95189|0
Puerto Vita|Holguín|21.075|-75.95278|0
Punta Alegre|Holguín|20.85192|-75.82545|0
Punta Garza|Holguín|21.0903|-75.9629|0
Punta Gorda|Holguín|20.63315|-74.85618|0
Punta Gorda|Holguín|20.67817|-75.33681|0
Punta Roja|Holguín|20.68625|-76.6185|0
Punta de Mulas|Holguín|20.99472|-75.57954|0
Punto Abajo|Holguín|20.4499|-75.76807|0
Punto Fijo|Holguín|20.89455|-76.03582|0
Punto Fijo|Holguín|20.92101|-76.43402|0
Purnio|Holguín|20.94143|-76.35396|0
Quemadito|Holguín|20.64845|-75.26079|0
Quemado del Negro|Holguín|20.60854|-74.82439|0
Quesigua|Holguín|20.60989|-74.81694|0
Quevedo|Holguín|20.75|-76.23333|0
Ramón Dos|Holguín|20.59899|-75.90961|0
Ramón Siete|Holguín|20.63097|-75.91627|0
Rancho Grande|Holguín|20.56762|-75.06454|0
Rancho Ocho|Holguín|20.78102|-76.01728|0
Raudal|Holguín|20.85243|-75.85001|0
Realengo|Holguín|20.66193|-76.06889|0
Realengo Dos|Holguín|21.01459|-76.38134|0
Realengo Juan Pablo|Holguín|21.04694|-75.84972|0
Realengo la Cuchilla|Holguín|20.7|-76.13333|0
Rejondón|Holguín|20.74022|-76.0531|0
Represa de Sojo|Holguín|20.56675|-75.84859|0
Retrete|Holguín|21.00614|-75.81677|0
Retrete Abajo|Holguín|21.03101|-75.79981|0
Rey Dos|Holguín|20.62881|-76.16214|0
Rodríguez Penín|Holguín|20.71444|-76.49722|0
Rolo Monterrey|Holguín|20.64819|-74.9261|0
Ronda|Holguín|21.09845|-75.77645|0
Río Colorado|Holguín|20.87132|-76.43182|0
Río Frío Primero|Holguín|20.62142|-75.3217|0
Río Frío Segundo|Holguín|20.60613|-75.32872|0
Río Grande|Holguín|20.63344|-75.31021|0
Río Grande Uno|Holguín|20.67161|-75.55153|0
Río Seco|Holguín|21.0463|-75.70051|0
Río Seco|Holguín|21.04577|-75.70078|0
Río Seco Catorce|Holguín|21.07108|-75.72286|0
Río Seco Diez y Siete|Holguín|21.09659|-75.70818|0
Sabana|Holguín|21.01667|-75.96667|0
Sabana|Holguín|20.69931|-75.39602|0
Sabana de Sojo|Holguín|20.59066|-75.86919|0
Sabana del Toro|Holguín|20.9081|-75.99491|0
Sabanazo|Holguín|20.80745|-76.69657|0
Sabanilla|Holguín|21.02829|-76.43507|0
Sabanilla Dos|Holguín|21.01179|-76.41087|0
Sabanilla Norte|Holguín|20.51861|-76.2705|0
Sabanilla de Birán|Holguín|20.51624|-75.89849|0
Sabino|Holguín|20.9575|-76.26722|0
Saetía|Holguín|20.76667|-75.53333|0
Saetía|Holguín|20.77575|-75.57625|0
Sagua de Tánamo|Holguín|20.5828|-75.24119|18282
Salsipuedes|Holguín|20.81181|-76.01666|0
Saltadero|Holguín|21.05|-76.05|0
Samá|Holguín|21.11764|-75.77167|0
Samá Arriba|Holguín|21.05447|-75.77744|0
San Agustín|Holguín|20.9375|-76.62556|0
San Agustín|Holguín|20.95282|-76.63741|0
San Andrés|Holguín|20.9782|-76.44045|0
San Andrés|Holguín|20.52262|-75.21846|0
San Antonio|Holguín|21.03333|-76.21667|0
San Antonio|Holguín|20.9|-75.83333|0
San Antonio|Holguín|21.10056|-76.10885|0
San Antonio|Holguín|20.75751|-76.51606|0
San Bartolo|Holguín|20.678|-76.19279|0
San Blas|Holguín|20.94083|-76.28556|0
San Blas|Holguín|20.72431|-76.3941|0
San Blás Arriba|Holguín|20.95376|-75.8103|0
San Camilo|Holguín|20.53291|-75.32112|0
San Fernando|Holguín|20.8696|-76.08252|0
San Francisco|Holguín|20.69695|-76.18671|0
San Francisco|Holguín|20.66667|-76.18333|0
San Germán|Holguín|20.59971|-76.1347|43892
San Jerónimo|Holguín|20.84604|-75.96752|0
San Joaquín|Holguín|20.83784|-76.07821|0
San José|Holguín|20.68333|-75.95|0
San José Concepción|Holguín|21.0875|-76.32361|0
San José Cuatro|Holguín|20.74853|-75.9436|0
San Juan|Holguín|21.075|-76.26694|0
San Juan|Holguín|20.91667|-76.08333|0
San Juan|Holguín|20.75767|-76.35459|0
San Juan|Holguín|20.52957|-75.1555|0
San Juan de las Puercas|Holguín|20.86944|-76.04111|0
San Lorenzo|Holguín|20.84888|-76.59564|0
San Marcelino|Holguín|21.05667|-76.42472|0
San Mateo|Holguín|21.10348|-76.38841|0
San Miguel|Holguín|21.05|-76.08333|0
San Miguel de Amasabo|Holguín|20.95082|-76.39052|0
San Miguel de Guajabales|Holguín|20.91224|-76.28396|0
San Pedro|Holguín|20.59682|-75.10967|0
San Rafael|Holguín|20.71529|-76.29037|0
San Rafael|Holguín|20.86406|-76.20574|0
San Rafael|Holguín|20.87613|-76.19519|0
San Ramón|Holguín|20.88639|-76.59339|0
San Vicente|Holguín|20.71556|-76.34278|0
Santa|Holguín|21.11833|-75.77333|0
Santa Amalia|Holguín|21.0625|-76.26472|0
Santa Ana|Holguín|20.91667|-75.88333|0
Santa Ana|Holguín|20.88717|-76.34992|0
Santa Clara|Holguín|21.03444|-76.30028|0
Santa Clara|Holguín|21.03333|-76.28333|0
Santa Cruz|Holguín|20.75174|-76.2324|0
Santa Cruz La Berta|Holguín|20.73278|-76.21115|0
Santa Elena|Holguín|21.06113|-76.03256|0
Santa Elena|Holguín|20.97141|-76.40318|0
Santa Gertrúdis|Holguín|20.78742|-76.51968|0
Santa Inés|Holguín|20.96667|-75.75|0
Santa Inés|Holguín|20.9106|-76.55902|0
Santa Inés|Holguín|20.67778|-76.47695|0
Santa Isabel|Holguín|21.07361|-76.31194|0
Santa Isabel|Holguín|20.98768|-76.09367|0
Santa Isabel Dos|Holguín|20.66722|-75.8416|0
Santa Isabel de Nipe|Holguín|20.66759|-75.83415|0
Santa Justa Arriba|Holguín|20.98058|-75.81404|0
Santa Lucía|Holguín|21.02921|-75.9935|0
Santa María|Holguín|21.07227|-76.15708|0
Santa María|Holguín|21.0|-75.66667|0
Santa María|Holguín|20.76577|-76.29544|0
Santa María|Holguín|20.85913|-76.09579|0
Santa Rita|Holguín|21.09306|-76.35194|0
Santa Rita|Holguín|20.75556|-76.31417|0
Santa Rita|Holguín|20.48778|-75.1841|0
Santa Rita|Holguín|20.78636|-76.46966|0
Santa Rita|Holguín|20.89074|-75.96847|0
Santa Rita|Holguín|20.66114|-75.55283|0
Santa Rita|Holguín|20.73459|-76.65647|0
Santa Rosa|Holguín|20.95|-75.98333|0
Santa Rosa|Holguín|20.95583|-76.40556|0
Santa Rosa|Holguín|20.91789|-76.00102|0
Santa Rosa Nueva|Holguín|20.91977|-75.99391|0
Santa Rosalía|Holguín|21.08333|-76.1|0
Santa Teresa|Holguín|20.78615|-76.49286|0
Santa Teresa|Holguín|20.82002|-76.11321|0
Santa Úrsula|Holguín|21.0684|-76.12169|0
Santo Domingo|Holguín|20.66667|-76.28333|0
Santo Tomás|Holguín|21.03101|-76.12026|0
Sao Arriba|Holguín|20.92869|-76.18953|0
Sao Carlos|Holguín|20.93847|-76.11704|0
Sao Churroso|Holguín|20.80111|-76.63278|0
Sao Corona|Holguín|20.49627|-75.89575|0
Sao Freno|Holguín|21.07258|-76.41106|0
Sao Granizo|Holguín|20.96283|-75.97652|0
Sao Nuevo|Holguín|20.94179|-76.02023|0
Sao Piedra|Holguín|20.75907|-76.56866|0
Sao Redondo|Holguín|20.954|-76.0378|0
Sao de los Hidalgos|Holguín|20.94298|-75.896|0
Saíto|Holguín|20.94574|-75.82546|0
Saíto|Holguín|20.58707|-75.99698|0
Seboruco|Holguín|20.61927|-75.669|0
Serones|Holguín|20.65|-75.76667|0
Serones Cuatro|Holguín|20.636|-75.75455|0
Serones Uno|Holguín|20.67432|-75.75776|0
Siboney|Holguín|20.69452|-76.3692|0
Siguaro|Holguín|20.54705|-75.22526|0
Silva Uno|Holguín|20.51884|-75.93071|0
Simón|Holguín|21.01653|-76.15076|0
Sindicato|Holguín|20.96667|-76.0|0
Sojo|Holguín|20.57309|-75.85265|0
Sojo Tres|Holguín|20.60257|-75.87292|0
Soledad|Holguín|20.935|-76.6194|0
Solíbano|Holguín|20.65653|-75.56508|0
Sucesores Fernández|Holguín|21.0|-76.05|0
Sánchez|Holguín|20.77444|-76.4925|0
Sánchez|Holguín|20.73639|-76.31972|0
Tacajó|Holguín|20.76667|-75.93333|0
Tacajó|Holguín|20.85338|-75.94806|0
Tacajó Viejo Abajo|Holguín|20.78719|-75.91538|0
Tacajó Viejo Arriba|Holguín|20.79923|-75.92193|0
Tacajó Viejo del Medio|Holguín|20.80721|-75.92939|0
Tacámara Cuatro|Holguín|20.68727|-76.0854|0
Tacámara Uno|Holguín|20.69552|-76.02858|0
Taita Roque|Holguín|20.99946|-75.94631|0
Talavera|Holguín|20.77542|-76.4144|0
Tasajera|Holguín|20.92447|-76.45134|0
Tasajera|Holguín|20.92578|-76.44967|0
Tasajeras|Holguín|20.9536|-75.77665|0
Tauler|Holguín|20.66088|-76.51571|0
Taza de Oro|Holguín|21.0575|-76.26917|0
Tejeda|Holguín|20.79722|-76.38056|0
Teresa|Holguín|20.81609|-76.27985|0
Teresita|Holguín|20.7|-76.16667|0
Teruel|Holguín|20.75056|-76.29139|0
Tibicial|Holguín|20.58333|-75.26667|0
Tierra Blanca|Holguín|20.86941|-75.87757|0
Tierra Buena|Holguín|20.81667|-75.9|0
Tillan|Holguín|21.02111|-75.915|0
Tinajitas|Holguín|20.97668|-75.84222|0
Tiojeno|Holguín|21.06667|-76.08333|0
Tomi|Holguín|20.82848|-76.36172|0
Tomí Dos|Holguín|20.83157|-76.39222|0
Tomí Uno|Holguín|20.85504|-76.38888|0
Tonquín|Holguín|21.07272|-75.91397|0
Topí Centro|Holguín|20.45365|-75.23661|0
Toribio|Holguín|20.58065|-75.94587|0
Torres|Holguín|20.9379|-76.14939|0
Tres Cañadas|Holguín|20.85655|-76.04522|0
Tres Palmas|Holguín|20.50996|-75.27477|0
Trinidad|Holguín|20.68931|-76.53966|0
Triunvirato|Holguín|21.00684|-75.90948|0
Tumbadero|Holguín|21.07057|-75.97103|0
Tumbadero|Holguín|21.07226|-76.23369|0
Tánamo|Holguín|20.66844|-75.35492|0
Téneme|Holguín|20.6826|-75.42234|0
Umoa|Holguín|21.02198|-76.30356|0
Unión Dos|Holguín|20.81385|-75.96255|0
Unión Ocho|Holguín|20.76032|-75.97672|0
Unión Seis|Holguín|20.78967|-75.96605|0
Unión Siete|Holguín|20.7844|-75.96956|0
Uñas|Holguín|21.01005|-76.31671|0
Uñas|Holguín|21.01055|-76.3172|0
Uñitas|Holguín|21.03583|-76.31301|0
Valanzuela|Holguín|20.66667|-75.65|0
Van Horne Dos|Holguín|20.57471|-76.08595|0
Varona|Holguín|20.94056|-75.7427|0
Vasconia|Holguín|20.58395|-76.1732|0
Vedado|Holguín|21.0|-75.95|0
Vega Larga|Holguín|20.5|-75.18333|0
Vega de Samá|Holguín|21.07661|-75.77115|0
Veguita Ocho|Holguín|20.96779|-75.75806|0
Veguita Tres|Holguín|20.93293|-75.75947|0
Veguitas|Holguín|20.96158|-75.75934|0
Veinte Rosas|Holguín|20.53934|-76.3126|0
Velasco|Holguín|21.08566|-76.34913|0
Victoria|Holguín|20.81667|-75.86667|0
Vidalina|Holguín|20.64264|-75.29296|0
Viet Nam|Holguín|20.59927|-76.39728|0
Vigía Dos|Holguín|20.68982|-75.76925|0
Vigía Uno|Holguín|20.68674|-75.75813|0
Villegas|Holguín|20.6|-76.13333|0
Vista Alegre|Holguín|21.01202|-76.23575|0
Vista Alegre|Holguín|20.972|-75.86315|0
Vista Alegre de Cañadón|Holguín|21.0838|-75.77341|0
Vista Hermosa|Holguín|21.05|-76.1|0
Vita|Holguín|21.0708|-75.95064|0
Viuda Cinco|Holguín|20.48586|-76.17129|0
Vivero Dos|Holguín|20.50855|-75.7634|0
Vuelta Larga|Holguín|20.70219|-75.62287|0
Vuelta Larga Cangregera|Holguín|20.72011|-75.63758|0
Woodfred|Holguín|20.56667|-75.71667|0
Yabazón|Holguín|21.02792|-76.18247|0
Yaguabito|Holguín|20.61963|-76.41721|0
Yaguabo|Holguín|20.63159|-76.42209|0
Yaguajay|Holguín|21.10263|-75.81503|0
Yaguajay|Holguín|21.10269|-75.81465|0
Yaguaneque|Holguín|20.65317|-75.06836|0
Yamagual|Holguín|20.5|-75.21667|0
Yamanigüey|Holguín|20.57895|-74.73727|0
Yaraniquén|Holguín|20.96597|-76.29079|0
Yareniquén|Holguín|20.9925|-76.28167|0
Yareyal|Holguín|20.87294|-76.35155|0
Yareyal Viejo|Holguín|20.87222|-76.36806|0
Yayal|Holguín|20.84207|-76.23095|0
Yirimia|Holguín|20.48243|-75.32693|0
Yuraguana|Holguín|21.02148|-76.49609|0
Zabala|Holguín|20.58333|-75.23333|0
Zaldívar|Holguín|20.96667|-75.83333|0
Zarza Arriba|Holguín|20.43593|-75.31254|0
Zarza del Medio|Holguín|20.43451|-75.29654|0
Abel Santa María|Isla de la Juventud|21.8908|-82.81091|0
Alicia|Isla de la Juventud|21.82678|-82.88978|0
Argelia Libre|Isla de la Juventud|21.68032|-82.90258|0
Arroyo Hondo|Isla de la Juventud|21.76166|-83.00315|0
Atanagildo Cagigal|Isla de la Juventud|21.7921|-82.95198|0
Avanzada|Isla de la Juventud|21.71153|-82.94147|0
Bacardi|Isla de la Juventud|21.82261|-82.95613|0
Baltazar|Isla de la Juventud|21.88014|-82.88581|0
Batey Nuevo|Isla de la Juventud|21.84756|-82.95993|0
Bibijagua|Isla de la Juventud|21.88966|-82.72994|0
Briones Montoto|Isla de la Juventud|21.69704|-82.68991|0
Calabaza|Isla de la Juventud|21.6547|-82.77824|0
Caleta Grande|Isla de la Juventud|21.51328|-83.10669|0
Casa Cay|Isla de la Juventud|21.8072|-82.73051|0
Casa de Botes|Isla de la Juventud|21.76306|-83.04583|0
Casa de Martí|Isla de la Juventud|21.86667|-82.81667|0
Cayama|Isla de la Juventud|21.78265|-82.71048|0
Cayo Largo del Sur|Isla de la Juventud|21.60519|-81.52192|0
Cayo Piedra|Isla de la Juventud|21.59541|-82.76503|0
Cerro del Descanso|Isla de la Juventud|21.74059|-82.83701|0
Cerámica Roja|Isla de la Juventud|21.88955|-82.83752|0
Ciego|Isla de la Juventud|21.86563|-82.80249|0
Ciro Redondo|Isla de la Juventud|21.88521|-82.90506|0
Clarita|Isla de la Juventud|21.73228|-82.76709|0
Cocodrilo|Isla de la Juventud|21.50072|-83.09841|0
Cocodrilo|Isla de la Juventud|21.59908|-81.50812|0
Columbia|Isla de la Juventud|21.82834|-82.74334|0
Combinado|Isla de la Juventud|21.62534|-81.56471|0
Cuarenta y Nueve|Isla de la Juventud|21.70427|-82.82446|0
Cuarenta y Uno|Isla de la Juventud|21.71779|-82.8455|0
Cuatro Caminos|Isla de la Juventud|21.81546|-82.94115|0
Cuba y Estrella|Isla de la Juventud|21.86932|-82.76165|0
Davis|Isla de la Juventud|21.52417|-83.12|0
Delio Chacón|Isla de la Juventud|21.88482|-82.76726|0
Delita|Isla de la Juventud|21.75833|-83.02222|0
El Abra|Isla de la Juventud|21.86774|-82.81759|0
El Alturo|Isla de la Juventud|21.80694|-82.94711|0
El Anón|Isla de la Juventud|21.84878|-82.83138|0
El Bosque|Isla de la Juventud|21.8233|-82.94262|0
El Canal|Isla de la Juventud|21.69372|-82.79151|0
El Cantío|Isla de la Juventud|21.76181|-82.78289|0
El Caolín|Isla de la Juventud|21.7686|-82.7726|0
El Chalet|Isla de la Juventud|21.68741|-82.66215|0
El Chalet|Isla de la Juventud|21.68993|-82.66632|0
El Fanguito|Isla de la Juventud|21.68606|-82.65463|0
El Guayabo|Isla de la Juventud|21.76594|-82.67661|0
El Hatio|Isla de la Juventud|21.76822|-82.94164|0
El Jaguar|Isla de la Juventud|21.71064|-82.77968|0
El Lago|Isla de la Juventud|21.88637|-82.81973|0
El Mamey|Isla de la Juventud|21.77833|-82.78419|0
El Mamey|Isla de la Juventud|21.84218|-82.81434|0
El Mijial|Isla de la Juventud|21.72448|-83.02218|0
El Naranjo|Isla de la Juventud|21.80956|-82.97275|0
El Pinar|Isla de la Juventud|21.80828|-82.96326|0
El Ranchón|Isla de la Juventud|21.8806|-82.76252|0
El Samurai|Isla de la Juventud|21.88736|-82.73881|0
El Tejar|Isla de la Juventud|21.87346|-82.76545|0
El Torno|Isla de la Juventud|21.81952|-82.71073|0
El Tronco|Isla de la Juventud|21.81161|-82.91903|0
El Vaquerito|Isla de la Juventud|21.83795|-82.82482|0
Elvira|Isla de la Juventud|21.90457|-82.83312|0
Envasadero|Isla de la Juventud|21.86206|-82.78707|0
Framboyán|Isla de la Juventud|21.74159|-82.74398|0
Francoy|Isla de la Juventud|21.8833|-82.81239|0
Frank País|Isla de la Juventud|21.75107|-82.77433|0
Frijoles|Isla de la Juventud|21.72846|-82.76192|0
Geología|Isla de la Juventud|21.79448|-82.97452|0
González|Isla de la Juventud|21.81317|-82.96943|0
Hatillo|Isla de la Juventud|21.79126|-82.93813|0
José Martí|Isla de la Juventud|21.85894|-82.80903|0
Julio A. Mella|Isla de la Juventud|21.66952|-82.76336|0
Julio Antonio Mella|Isla de la Juventud|21.64526|-82.75733|0
Júcaro|Isla de la Juventud|21.81562|-82.72585|0
La Caoba|Isla de la Juventud|21.89011|-82.78283|0
La Castellana|Isla de la Juventud|21.81323|-82.96294|0
La Cañada|Isla de la Juventud|21.71341|-82.91996|0
La Ceiba|Isla de la Juventud|21.72709|-82.78872|0
La Chela|Isla de la Juventud|21.89476|-82.81639|0
La Clotilde|Isla de la Juventud|21.72256|-82.7665|0
La Cunagua|Isla de la Juventud|21.715|-82.83034|0
La Demajagua|Isla de la Juventud|21.81428|-82.95428|0
La Esperanza|Isla de la Juventud|21.78769|-83.00506|0
La Fe|Isla de la Juventud|21.7418|-82.7559|0
La Fuente Luminosa|Isla de la Juventud|21.87348|-82.75139|0
La Granjita|Isla de la Juventud|21.73163|-82.74286|0
La Guanábana|Isla de la Juventud|21.8313|-82.76032|0
La Isabel|Isla de la Juventud|21.6721|-82.69957|0
La Jungla|Isla de la Juventud|21.74419|-82.79118|0
La Loma|Isla de la Juventud|21.88533|-82.73622|0
La María|Isla de la Juventud|21.78799|-82.73843|0
La Melvis|Isla de la Juventud|21.75658|-82.92063|0
La Mina|Isla de la Juventud|21.76444|-83.00972|0""",
        """La Palma|Isla de la Juventud|21.84953|-82.70494|0
La Palmita|Isla de la Juventud|21.80433|-82.74543|0
La Pera|Isla de la Juventud|21.90361|-82.8177|0
La Providencia|Isla de la Juventud|21.87077|-82.78228|0
La Reforma|Isla de la Juventud|21.68789|-82.64945|0
La Sacra|Isla de la Juventud|21.83621|-82.92414|0
La Soñada|Isla de la Juventud|21.72128|-82.78514|0
La Tayadosa|Isla de la Juventud|21.83566|-82.93428|0
La Teresa|Isla de la Juventud|21.90652|-82.8215|0
La Tumbita|Isla de la Juventud|21.80155|-82.74609|0
La Vecina|Isla de la Juventud|21.87486|-82.78937|0
La Vega|Isla de la Juventud|21.63258|-82.73775|0
La Veguita|Isla de la Juventud|21.74026|-82.84842|0
La Victoria|Isla de la Juventud|21.71875|-82.93135|0
La Vigía|Isla de la Juventud|21.83076|-82.90778|0
La Vistosa|Isla de la Juventud|21.80875|-82.94398|0
Las Conyugales|Isla de la Juventud|21.87097|-82.76637|0
Las Cruces|Isla de la Juventud|21.79153|-82.97712|0
Las Delicias|Isla de la Juventud|21.74409|-82.73964|0
Las Jaguas|Isla de la Juventud|21.62917|-82.75969|0
Las Monjas|Isla de la Juventud|21.75314|-82.75214|0
Las Nuevas|Isla de la Juventud|21.82941|-82.91063|0
Las Tunas|Isla de la Juventud|21.64656|-82.85209|0
Las Yagrumas|Isla de la Juventud|21.85607|-82.82548|0
Loma Vista|Isla de la Juventud|21.76665|-82.94338|0
Los Almácigos|Isla de la Juventud|21.74117|-82.80839|0
Los Cocos|Isla de la Juventud|21.64325|-81.43827|0
Los Cocos|Isla de la Juventud|21.70556|-82.7605|0
Los Colonos|Isla de la Juventud|21.8957|-82.83029|0
Los Colonos|Isla de la Juventud|21.89692|-82.83285|0
Los Fernández|Isla de la Juventud|21.86517|-82.80669|0
Los Mangos|Isla de la Juventud|21.74306|-82.73334|0
Los Mangos de Atanagildo|Isla de la Juventud|21.8007|-82.94862|0
Los Mangos de Chacón|Isla de la Juventud|21.88044|-82.77091|0
Los Ramos|Isla de la Juventud|21.78728|-82.72757|0
Maceo|Isla de la Juventud|21.51223|-83.02209|0
Magna|Isla de la Juventud|21.84077|-82.94253|0
Mal País|Isla de la Juventud|21.7812|-82.78256|0
Manantial|Isla de la Juventud|21.88255|-82.83409|0
Maquinaria|Isla de la Juventud|21.85636|-82.78796|0
Marina Cayo Largo|Isla de la Juventud|21.62695|-81.57417|150
McKinley|Isla de la Juventud|21.88194|-82.91917|0
Micro-Setenta|Isla de la Juventud|21.89612|-82.81102|0
Nasareno|Isla de la Juventud|21.88059|-82.80016|0
Nicaragua Libre|Isla de la Juventud|21.88517|-82.90514|0
Norman Nelson|Isla de la Juventud|21.81883|-82.89896|0
Nueva Gerona|Isla de la Juventud|21.88759|-82.80662|20264
Palm Grove|Isla de la Juventud|21.9085|-82.83935|0
Partagás|Isla de la Juventud|21.76122|-82.7743|0
Paso del Medio|Isla de la Juventud|21.85|-82.88333|0
Patria|Isla de la Juventud|21.85505|-82.80268|0
Patricio Lumumba|Isla de la Juventud|21.71562|-82.81878|0
Penrose|Isla de la Juventud|21.76583|-82.6675|0
Piedras Azules|Isla de la Juventud|21.72918|-82.78466|0
Placeres|Isla de la Juventud|21.81888|-82.96413|0
Reina Amalia|Isla de la Juventud|21.90452|-82.81338|0
Reparto Alturas de Nueva Gerona|Isla de la Juventud|21.88133|-82.79984|0
Reparto las Casas|Isla de la Juventud|21.88333|-82.8|0
Residencial Santa Fe|Isla de la Juventud|21.71667|-82.78333|0
Rincón del Guanal|Isla de la Juventud|21.47493|-82.82273|0
Rollo Lazo|Isla de la Juventud|21.82986|-82.8901|0
Saigon|Isla de la Juventud|21.87912|-82.79403|0
Salvador Díaz|Isla de la Juventud|21.84741|-82.70763|0
San Diego|Isla de la Juventud|21.88262|-82.83078|0
San Francisco de la Vega|Isla de la Juventud|21.62146|-82.74855|0
San Francisco de las Piedras|Isla de la Juventud|21.78333|-82.83333|0
San Pedro|Isla de la Juventud|21.63139|-82.88972|0
San Pedro|Isla de la Juventud|21.64974|-82.86042|0
Santa Ana|Isla de la Juventud|21.83649|-82.84929|0
Santa Ana|Isla de la Juventud|21.8447|-82.82897|0
Santa Bárbara|Isla de la Juventud|21.81667|-83.01667|0
Santa Elena|Isla de la Juventud|21.80951|-82.90991|0
Santa Elena|Isla de la Juventud|21.83171|-82.87774|0
Santa María|Isla de la Juventud|21.88288|-82.89419|0
Santa Rosalía|Isla de la Juventud|21.8|-82.78333|0
Sao del Indio|Isla de la Juventud|21.7663|-82.9456|0
Sierra Maestra|Isla de la Juventud|21.88977|-82.78329|0
Sierra de Caballos|Isla de la Juventud|21.88721|-82.79514|0
Siguanea|Isla de la Juventud|21.63008|-82.96338|0
Taller de Maquinaria|Isla de la Juventud|21.88283|-82.89418|0
Tecnológico|Isla de la Juventud|21.74846|-82.93254|0
Trece de Marzo|Isla de la Juventud|21.84191|-82.83121|0
Vista del Río|Isla de la Juventud|21.85|-82.81667|0
Zoila|Isla de la Juventud|21.79216|-82.97711|0
Abel Santamaría|La Habana|23.00629|-82.41129|0
Adelaida|La Habana|23.0|-82.38333|0
Agromar|La Habana|23.14427|-82.16484|0
Alamar|La Habana|23.15794|-82.27837|100000
Alameda del Siboney|La Habana|23.07674|-82.47956|0
Aldabó|La Habana|23.05657|-82.38141|0
Aldecoa|La Habana|23.11667|-82.4|0
Almendares|La Habana|23.11012|-82.42322|240000
Alta Habana|La Habana|23.06302|-82.39542|7865
Altstadt|La Habana|23.1333|-82.35|0
Alturas de Bellavista|La Habana|23.01667|-82.35|0
Alturas de Cubanacán|La Habana|23.08333|-82.46667|0
Alturas de Luyanó|La Habana|23.09238|-82.32505|0
Alturas de Marbella|La Habana|23.15556|-82.16528|0
Alturas de Miramar|La Habana|23.12099|-82.41438|0
Alturas de San Agustín|La Habana|23.06368|-82.35013|0
Alturas de Villa María|La Habana|23.09133|-82.27977|0
Alturas de la Coronela|La Habana|23.06667|-82.46667|0
Alturas de la Habana|La Habana|23.0593|-82.4004|0
Alturas de la Víbora|La Habana|23.05898|-82.36458|0
Alturas del Mirador|La Habana|23.08308|-82.30429|0
Alturas del Vedado|La Habana|23.11438|-82.40047|0
Ampliación de Almendares|La Habana|23.10459|-82.43111|0
Ampliación de Cruz Verde|La Habana|23.05|-82.26667|0
Ampliación de Mulgoba|La Habana|22.98333|-82.36667|0
América|La Habana|23.00565|-82.36499|0
Apolo|La Habana|23.08333|-82.36667|0
Arango|La Habana|23.08214|-82.1829|0
Aranguito|La Habana|23.06667|-82.18333|0
Arday|La Habana|23.05|-82.38333|0
Arenal|La Habana|23.0428|-82.42218|0
Arimao|La Habana|23.06028|-82.44806|0
Arroyo Apolo|La Habana|23.07918|-82.35847|0
Arroyo Arenas|La Habana|23.13333|-82.15|0
Arroyo Arenas|La Habana|23.04657|-82.46718|0
Arroyo Naranjo|La Habana|23.03811|-82.37703|210053
Asiento de Camarones|La Habana|23.1|-82.2|0
Atabey|La Habana|23.07372|-82.46533|0
Ayestaran|La Habana|23.12028|-82.38113|0
Azotea|La Habana|23.11613|-82.31401|0
Bacuranao|La Habana|23.15|-82.2|0
Bacuranao|La Habana|23.13005|-82.24174|0
Bacuranao|La Habana|23.17413|-82.23748|0
Bajurayabo|La Habana|23.13194|-82.17833|0
Balcón de la Lisa|La Habana|23.05346|-82.4476|147415
Baldonado|La Habana|22.96667|-82.36667|0
Baluarte|La Habana|23.008|-82.39307|0
Barbosa|La Habana|23.06667|-82.31669|0
Barlovento|La Habana|23.09044|-82.49194|0
Barreras|La Habana|23.14621|-82.2137|0
Barrio Obrero|La Habana|23.10722|-82.33365|0
Batista|La Habana|23.09531|-82.35269|0
Bellavista|La Habana|23.11476|-82.32294|0
Bello Veintiséis|La Habana|23.04811|-82.44995|0
Belot|La Habana|23.13333|-82.31667|0
Belvedere|La Habana|23.15|-82.33333|0
Belén|La Habana|23.09278|-82.41306|0
Berenguer|La Habana|23.01458|-82.37382|0
Berroa|La Habana|23.14121|-82.25945|0
Blanquizal|La Habana|23.05|-82.25|0
Boca Ciega|La Habana|23.16957|-82.15807|0
Boca Ciega|La Habana|23.16889|-82.15861|0
Boyeros|La Habana|23.0072|-82.4017|188593
Brisas del Mar|La Habana|23.17184|-82.1078|0
Buena Vista|La Habana|23.09971|-82.4259|0
Buenavista|La Habana|22.98333|-82.4|0
Buenos Aires|La Habana|23.07149|-82.32811|0
Burón|La Habana|23.05|-82.35|0
Calabazar|La Habana|23.01611|-82.37249|0
California|La Habana|23.09391|-82.33518|0
Callejón del Caimito|La Habana|23.01605|-82.44528|0
Cambute|La Habana|23.08033|-82.27428|0
Campo Alegre|La Habana|23.08242|-82.31013|0
Campo Florido|La Habana|23.12009|-82.1268|0
Cantarranas|La Habana|23.03258|-82.47956|0
Caonao|La Habana|23.08333|-82.43333|0
Capdevila|La Habana|23.05198|-82.40054|0
Capri|La Habana|23.04659|-82.36488|0
Casablanca|La Habana|23.14292|-82.3399|3433
Casino Deportivo|La Habana|23.08883|-82.38328|0
Catalina|La Habana|23.00945|-82.32904|0
Celimar|La Habana|23.17385|-82.2323|0
Central|La Habana|23.08562|-82.33306|0
Central|La Habana|23.05722|-82.41917|0
Centro Habana|La Habana|23.13488|-82.36893|158151
Cerro|La Habana|23.10789|-82.38356|132351
Chibas|La Habana|23.13397|-82.30691|0
Ciruela|La Habana|23.121|-82.32502|0
Ciudad Camilo Cienfuegos|La Habana|23.16076|-82.32798|178041
Ciudad Escolar Libertad|La Habana|23.0836|-82.43197|0
Ciudad Jardín|La Habana|23.04174|-82.32607|0
Ciudamar|La Habana|23.09941|-82.32639|0
Coca|La Habana|23.09648|-82.12929|0
Coco Solo|La Habana|23.07343|-82.43844|0
Cojo Mesa|La Habana|22.99526|-82.23188|0
Cojímar|La Habana|23.16481|-82.30116|20390
Columbia|La Habana|23.09998|-82.41669|0
Constantino|La Habana|23.08086|-82.40675|0
Consuelo|La Habana|23.0|-82.4|0
Corona|La Habana|23.15|-82.15|0
Corral de Piedras|La Habana|23.01722|-82.25725|0
Corralito|La Habana|23.13333|-82.3|0
Cotorro|La Habana|23.0325|-82.26056|0
Cruz Verde|La Habana|23.12519|-82.31159|0
Cruz de Piedra|La Habana|23.01667|-82.46667|0
Cruz de Piedra|La Habana|23.10975|-82.2525|0
Cuatro Caminos|La Habana|23.00574|-82.21676|0
Cuatro Caminos de Falcón|La Habana|23.05|-82.48333|0
Cubanacán|La Habana|23.084|-82.44949|0
Cuervo|La Habana|23.07428|-82.32699|0
Delicias|La Habana|23.08167|-82.30139|0
Diez Caballerías|La Habana|23.00907|-82.31152|0
Diez de Octubre|La Habana|23.0881|-82.3597|227293
Diezmero|La Habana|23.07924|-82.31006|0
Dignora|La Habana|23.00496|-82.39006|0
Dolores|La Habana|22.98333|-82.33333|0
Doña Felicia|La Habana|23.11667|-82.15|0
Doña María|La Habana|22.98333|-82.33333|0
D’ Beche|La Habana|23.11664|-82.2994|0
Economía|La Habana|23.0|-82.4|0
El Atrevido|La Habana|23.02567|-82.46952|0
El Calvario|La Habana|23.05566|-82.33167|0
El Cano|La Habana|23.03306|-82.45898|0
El Chico|La Habana|23.01307|-82.4529|0
El Chorro|La Habana|23.05885|-82.31285|0
El Comodoro|La Habana|23.04912|-82.34307|0
El Corojo|La Habana|23.07579|-82.29896|0
El Criollo|La Habana|22.98333|-82.41667|0
El Dique|La Habana|23.01667|-82.23333|0
El Doctor|La Habana|23.04305|-82.43953|0
El Globo|La Habana|23.00723|-82.35535|0
El Mamey|La Habana|22.99505|-82.23604|0
El Mamey|La Habana|23.01033|-82.29412|0
El Moro|La Habana|23.07297|-82.3383|0
El Palmar|La Habana|23.06251|-82.42825|0
El Palmar|La Habana|23.10812|-82.25215|0
El Paraíso|La Habana|22.99901|-82.22274|0
El Píe|La Habana|23.05952|-82.43395|0
El Recreo|La Habana|22.96667|-82.4|0
El Retiro|La Habana|23.06164|-82.33079|0
El Retiro|La Habana|23.13333|-82.18333|0
El Rincón|La Habana|23.16667|-82.1|0
El Rincón|La Habana|22.95293|-82.41201|0
El Roble|La Habana|23.06991|-82.51242|0
El Rosario|La Habana|23.05018|-82.35711|0
El Sevillano|La Habana|23.08466|-82.37011|0
Elena|La Habana|23.06196|-82.44089|0
Elisa|La Habana|23.14331|-82.25972|0
Eléctrico|La Habana|23.04555|-82.33327|0
Embil|La Habana|23.06931|-82.39114|0
Entronque San Miguel|La Habana|23.08625|-82.2802|0
Ermita|La Habana|23.05959|-82.46926|0
Estefano|La Habana|23.11667|-82.13333|0
Federal|La Habana|23.10539|-82.28931|0
Fernanda|La Habana|23.10137|-82.33833|0
Fierabras|La Habana|23.11667|-82.13333|0
Figueredo|La Habana|23.0|-82.4|0
Finlay|La Habana|23.0825|-82.41446|0
Flores|La Habana|23.09014|-82.4684|0
Fontanar|La Habana|23.02389|-82.408|178601
Francisco Tamayo|La Habana|23.00271|-82.47023|0
Frank País|La Habana|22.97393|-82.30516|0
Fraternidad|La Habana|23.06083|-82.3458|0
García|La Habana|23.03079|-82.37592|0
Gaspar|La Habana|22.96667|-82.4|0
General Peraza|La Habana|23.0|-82.38333|0
Gran Boulevard|La Habana|23.05167|-82.37361|0
Guanabacoa|La Habana|23.12518|-82.30067|112964
Guanabo|La Habana|23.16831|-82.13737|5087
Guanabo Viejo|La Habana|23.1494|-82.11971|0
Guayaba|La Habana|23.10321|-82.29291|0
Guiteras|La Habana|23.14398|-82.30588|0
Habana Nueva|La Habana|23.12076|-82.31965|0
Hanabanilla|La Habana|23.15|-82.11667|0
Hatuey|La Habana|23.02875|-82.26083|0
Havana|La Habana|23.13302|-82.38304|2163824
Herminia|La Habana|23.04046|-82.41267|0
Independencia Este|La Habana|23.12794|-82.27283|0
Instituto Nacional de Ahorro y Viviendas|La Habana|23.00602|-82.42932|0
Jacomino|La Habana|23.0976|-82.33106|0
Jaimanitas|La Habana|23.08996|-82.48609|0
Jesus María|La Habana|23.08944|-82.41556|0
Jesús María|La Habana|23.1|-82.18333|0
Jesús Nazareno|La Habana|23.00991|-82.38407|0
Jesús del Monte|La Habana|23.10417|-82.35167|0
Josefita|La Habana|23.06667|-82.23333|0
José Machado|La Habana|23.01597|-82.41135|0
Juan de Dios Fraga|La Habana|23.0445|-82.48423|0
Juanelo|La Habana|23.09551|-82.33999|0
Julio Trigo|La Habana|23.00785|-82.44548|0
Kohly|La Habana|23.05939|-82.39416|0
La Abeja|La Habana|23.11667|-82.23333|0
La Aurora|La Habana|23.0056|-82.38528|0
La Brigida|La Habana|22.98333|-82.25|0
La Cabaña|La Habana|23.15034|-82.34766|0
La Caridad|La Habana|22.9992|-82.24779|0
La Caña Brava|La Habana|23.13333|-82.11667|0
La Ceiba|La Habana|23.10177|-82.4153|0
La Chata|La Habana|23.03333|-82.38333|0
La Concepción|La Habana|23.10865|-82.29965|0
La Concepcíon|La Habana|23.02915|-82.47563|0
La Condesa|La Habana|23.08333|-82.21667|0
La Coronela|La Habana|23.06476|-82.46889|0
La Cuevita|La Habana|23.09384|-82.3149|0
La Cumbre|La Habana|23.08279|-82.32072|0
La Esperanza|La Habana|23.05|-82.36667|0
La Esperanza|La Habana|23.05|-82.23333|0
La Esperanza|La Habana|23.01394|-82.36038|0
La Fagosa|La Habana|23.00909|-82.37766|0
La Flora|La Habana|23.07953|-82.31737|0
La Gallega|La Habana|23.13028|-82.21861|0
La Guarapeta|La Habana|22.98468|-82.22875|0
La Güinera|La Habana|23.04685|-82.35751|0
La Güira|La Habana|23.1|-82.23333|0
La Habana Vieja|La Habana|23.13028|-82.35306|95383
La Hilda|La Habana|23.13333|-82.11667|0
La Jata|La Habana|23.12303|-82.29058|0
La Laguna|La Habana|23.01801|-82.26599|0
La Lima|La Habana|23.12558|-82.28352|0
La Lisa|La Habana|23.06768|-82.44286|0
La Loma|La Habana|23.13333|-82.28333|0
La Luisa|La Habana|22.98333|-82.41667|0
La Majagua|La Habana|22.96667|-82.41667|0
La Margarita|La Habana|23.1|-82.13333|0
La Margarita|La Habana|23.05223|-82.25803|0
La Marianita|La Habana|23.05638|-82.43373|0
La Narcisa|La Habana|23.11482|-82.28968|0
La Palmita|La Habana|23.06657|-82.25184|0
La Playa|La Habana|23.0865|-82.45444|0
La Portada|La Habana|22.99405|-82.22221|0
La Prosperidad|La Habana|23.06306|-82.30177|0
La Rosa|La Habana|23.00622|-82.45586|0
La Rosalía|La Habana|23.01667|-82.23333|0
La Rosita|La Habana|23.07262|-82.30809|0
La Sierra|La Habana|23.11504|-82.42036|0
La Solita|La Habana|23.0781|-82.33164|0
La Tolla|La Habana|23.0929|-82.30103|0
La Unión|La Habana|22.96667|-82.38333|0
La Vereda|La Habana|23.0521|-82.24438|0
La Yuca|La Habana|23.07375|-82.27669|0
Las Barrancas|La Habana|23.05|-82.25|0
Las Brisas|La Habana|23.04487|-82.25778|0
Las Cañas|La Habana|23.02291|-82.37437|0
Las Cañas|La Habana|23.11176|-82.30486|0
Las Delicias|La Habana|23.05|-82.25|0
Las Dichosas|La Habana|23.09882|-82.26589|0
Las Granjas|La Habana|23.05015|-82.28615|0
Las Granjas|La Habana|23.0883|-82.2899|0
Las Guásimas|La Habana|23.00692|-82.29731|0
Las Lajas|La Habana|23.06899|-82.32496|0
Las Lomas|La Habana|23.11667|-82.3|0
Las Mercedes|La Habana|23.00386|-82.47822|0
Las Minas del Petróleo|La Habana|23.15228|-82.20337|0
Las Piedras|La Habana|23.06667|-82.23333|0
Las Piedras|La Habana|23.07101|-82.29746|0
Lawton|La Habana|23.09512|-82.35852|0
Leader|La Habana|23.03333|-82.25|5612
Lechuga|La Habana|22.98333|-82.26667|0
Libertad|La Habana|23.05|-82.26667|0
Libertad|La Habana|23.01856|-82.47621|0
Lolita|La Habana|23.05505|-82.29384|0
Loma|La Habana|23.16667|-82.3|0
Loma de Piedra|La Habana|23.12329|-82.25576|0
Loma de Tierra|La Habana|23.02718|-82.24412|0
Los Cocos|La Habana|22.95889|-82.39833|0
Los Espiritistas|La Habana|23.05|-82.25|0
Los Mameyes|La Habana|23.06528|-82.36222|0
Los Mangos|La Habana|23.09488|-82.25104|0
Los Mangos|La Habana|23.065|-82.29615|0
Los Naturalistas|La Habana|23.11547|-82.27402|0
Los Palacios|La Habana|23.11607|-82.27911|0
Los Panecitos|La Habana|23.06796|-82.30056|0
Los Pinos|La Habana|23.06567|-82.37685|0
Los Pinos|La Habana|23.09912|-82.29178|0
Los Pocitos|La Habana|23.06818|-82.43399|0
Los Quemados|La Habana|23.07831|-82.43079|0
Los Ramos|La Habana|23.01813|-82.43575|0
Los Ángeles|La Habana|23.07068|-82.42342|0
Lotería|La Habana|23.03778|-82.25472|0
Lourdes|La Habana|23.00028|-82.48222|0
Lucero|La Habana|23.08333|-82.33333|0
Luyanó|La Habana|23.10917|-82.35882|0
Luyanó Moderno|La Habana|23.09575|-82.3224|0
Malcaja|La Habana|23.01048|-82.42114|0
Mamey Segundo|La Habana|22.99381|-82.24405|0
Managua|La Habana|22.97482|-82.29011|0
Mantilla|La Habana|23.06794|-82.34143|206918
Manuel Martínez Prieto|La Habana|23.05339|-82.42198|0
Marbella|La Habana|23.16815|-82.14855|0
Marianao|La Habana|23.07387|-82.42969|134057
Marrero|La Habana|23.01038|-82.39189|0
Martí|La Habana|23.08738|-82.39213|0
Martín Pérez|La Habana|23.10665|-82.32859|0
María Luisa|La Habana|23.07403|-82.31445|0
María Santísima|La Habana|23.06713|-82.31962|0
María del Carmen|La Habana|23.03793|-82.40361|0
Mata Siete|La Habana|23.11699|-82.30776|0
Mazorra|La Habana|23.0095|-82.40063|0
Mañana|La Habana|23.10938|-82.32021|0
Medrano|La Habana|23.07028|-82.42278|0
Mendoza|La Habana|23.1|-82.38333|0
Mercedes|La Habana|23.0|-82.4|0
Mercedita|La Habana|23.05914|-82.29413|0
Mi Gloria|La Habana|23.09862|-82.27902|0
Mi Villa|La Habana|23.09833|-82.28083|0
Minas|La Habana|23.12395|-82.19537|0
Mira Flores Nuevo|La Habana|23.07779|-82.38224|0
Mira Flores Viejo|La Habana|23.07093|-82.38102|0
Mirador de Lawton|La Habana|23.08716|-82.3441|0
Miramar|La Habana|23.11783|-82.43025|0
Modelo|La Habana|23.11751|-82.32838|0
Monterrey|La Habana|23.09722|-82.31069|0
Moralitos|La Habana|23.01667|-82.23333|0
Murgas|La Habana|22.98725|-82.44059|0
Nalón|La Habana|23.11398|-82.29242|0
Naranjito|La Habana|23.07939|-82.3769|27209
Naranjo|La Habana|23.11923|-82.2887|0
Neptuno|La Habana|23.03333|-82.45|0
Novoa|La Habana|23.05542|-82.44207|0
Nuestra Señora de la Luz|La Habana|23.13333|-82.16667|0
Nuestra Señora del Carmen|La Habana|23.1|-82.25|0
Nuestra Señora del Pilar|La Habana|22.95|-82.43333|0
Nuestra Señora del Rosario|La Habana|23.16667|-82.08333|0
Nueva Luisa|La Habana|22.96667|-82.35|0
Nuevo Vedado|La Habana|23.11809|-82.40175|0
Náutico|La Habana|23.09492|-82.45936|0
Pacheco|La Habana|23.03585|-82.43609|0
Pan American|La Habana|23.0|-82.4|0
Paquito González|La Habana|22.98923|-82.24776|0
Parajan|La Habana|23.05901|-82.2818|0
Paraíso|La Habana|23.04816|-82.28056|0
Parcelación Emilio Mola|La Habana|23.06667|-82.28333|0
Parcelación Moderna|La Habana|23.04288|-82.3223|0
Patricio Lumumba|La Habana|23.07174|-82.37104|0
Pepito Tey|La Habana|23.16779|-82.22217|0
Peñalver|La Habana|23.09198|-82.22684|0
Peñas Altas|La Habana|23.16632|-82.11881|0
Playa Bacuranao|La Habana|23.16667|-82.23333|0
Plaza de la Revolución|La Habana|23.11936|-82.39197|139135
Poco a Poco|La Habana|23.15|-82.25|0
Poey|La Habana|23.06567|-82.36659|0
Pogolotti|La Habana|23.0812|-82.41712|0
Progreso|La Habana|22.95|-82.38333|0
Puente Nuevo|La Habana|23.07083|-82.40397|0
Puente Trino|La Habana|23.06667|-82.15|0
Puentes Grandes|La Habana|23.1|-82.4|5830
Puerto Escondido|La Habana|22.95|-82.4|0
Punta Brava|La Habana|23.01722|-82.49828|0
Párraga|La Habana|23.05844|-82.3534|0
Querejeta|La Habana|23.10051|-82.44279|0
Quesada|La Habana|23.11667|-82.11667|0
Rancho Boyeros|La Habana|22.99885|-82.38638|0
Rancho Pekita|La Habana|23.15|-82.26667|0
Raul Suárez|La Habana|23.01369|-82.44808|0
Reboredo|La Habana|23.06704|-82.28726|0
Regla|La Habana|23.12576|-82.33058|44431
Reparto Afan|La Habana|23.1|-82.33333|0
Reparto Especial|La Habana|22.96667|-82.4|0
Reparto Guadalupe|La Habana|22.98333|-82.38333|0
Reparto La Caridad|La Habana|22.96667|-82.38333|0
Reparto Mulgoba|La Habana|22.975|-82.38167|0
Reparto Nuevo|La Habana|23.07389|-82.51167|0
Reparto Santa María del Mar|La Habana|23.16667|-82.18333|0
Reparto Tessie|La Habana|22.96667|-82.38333|0
Repollo|La Habana|23.09995|-82.26567|0
Residencial Almendares|La Habana|23.06181|-82.4036|0
Residencial América|La Habana|23.05405|-82.26819|0
Residencial Bahía|La Habana|23.13333|-82.3|0
Residencial Guanabacoa|La Habana|23.13333|-82.25|0
Residencial La Primavera Palma|La Habana|23.05|-82.28333|0
Residencial Paraíso|La Habana|23.05|-82.28333|0
Residencial Porta|La Habana|23.01667|-82.35|0
Residencial Vía Túnel|La Habana|23.14992|-82.30906|0
Ricabar|La Habana|23.12356|-82.27765|0
Roble|La Habana|23.13178|-82.29344|0
Rosario|La Habana|23.13333|-82.15|0
Rosario|La Habana|23.02495|-82.30943|0
Rosita|La Habana|23.13333|-82.18333|0
Río Verde|La Habana|23.0184|-82.39444|0
Sabana Sabanilla|La Habana|23.01667|-82.25|0
San Agustín|La Habana|23.05444|-82.46472|0
San Fernando|La Habana|22.95|-82.41667|0
San Francisco|La Habana|23.00331|-82.48432|0
San Francisco de Paula|La Habana|23.06325|-82.29619|1425
San Hilario|La Habana|23.14228|-82.29295|0
San José|La Habana|23.13333|-82.13333|0
San José|La Habana|23.06667|-82.25|0
San José|La Habana|22.98333|-82.48333|0
San José|La Habana|22.96667|-82.4|0
San Juan|La Habana|23.01188|-82.4313|0
San Juan de los Pinos|La Habana|23.09196|-82.31119|0
San Luis|La Habana|23.01667|-82.41667|0
San Manuel|La Habana|23.13333|-82.18333|0
San Manuel|La Habana|23.0081|-82.30034|0
San Matías|La Habana|23.07881|-82.32345|0
San Miguel del Padrón|La Habana|23.09544|-82.32669|159273
San Nicolás|La Habana|23.11667|-82.15|0
San Rafael|La Habana|23.05|-82.45|0
San Rafael|La Habana|22.95|-82.43333|0
Sanguily|La Habana|23.07242|-82.42962|0
Santa Amalia|La Habana|23.07876|-82.36417|0
Santa Amelia|La Habana|22.98797|-82.23646|0
Santa Ana|La Habana|22.95|-82.41667|0
Santa Ana|La Habana|23.02628|-82.25939|0
Santa Bárbara|La Habana|23.05881|-82.11854|0
Santa Catalina|La Habana|23.09472|-82.38806|0
Santa Emilia|La Habana|23.03333|-82.25|0
Santa Fe|La Habana|23.07499|-82.51656|0
Santa Felicia|La Habana|23.08686|-82.42014|0
Santa Fé|La Habana|23.12992|-82.26163|0
Santa Isabel|La Habana|23.01906|-82.25368|0
Santa Lucía|La Habana|22.98333|-82.36667|0
Santa María|La Habana|22.96667|-82.38333|0
Santa María del Mar|La Habana|23.17334|-82.19393|0
Santa María del Rosario|La Habana|23.06109|-82.25717|0
Santa Rosa|La Habana|23.06667|-82.23333|0
Santa Rosa|La Habana|23.0|-82.31667|0
Santa Teresa|La Habana|23.0613|-82.31078|0
Santiago de las Vegas|La Habana|22.97|-82.38694|35241
Santos Suárez|La Habana|23.10525|-82.37058|0
Segunda Altura de Luyano|La Habana|23.1|-82.31667|0
Siboney|La Habana|23.08075|-82.46748|0
Siboney|La Habana|23.06296|-82.2887|0
Sierra Maestra|La Habana|22.96858|-82.35638|0
Sierra Maestra|La Habana|22.95899|-82.29321|0
Silvestre|La Habana|23.0082|-82.2886|0
Sitio Álvarez|La Habana|23.01667|-82.25|0
Tapastillo|La Habana|23.03333|-82.11667|0
Tarará|La Habana|23.17452|-82.20655|4512
Tejas|La Habana|23.07948|-82.31227|0
Tirabeque Dos|La Habana|22.95254|-82.36843|0
Trebol|La Habana|23.02872|-82.37977|0
Trigal|La Habana|23.03909|-82.37214|0
Turey|La Habana|23.13333|-82.21667|0
Unidad Residencial Habana del Este|La Habana|23.16667|-82.31667|0
Valle Grande|La Habana|23.00984|-82.4731|0
Varela|La Habana|23.11016|-82.32819|0
Vedado|La Habana|23.13767|-82.39339|108369
Vedado del Cotorro|La Habana|23.05|-82.25|74650
Veracruz|La Habana|23.07634|-82.31891|0
Versalles|La Habana|23.06861|-82.44833|0
Vieja Linda|La Habana|23.05299|-82.37029|0
Villa Carmen|La Habana|23.00679|-82.29142|0
Villa María|La Habana|23.10242|-82.28753|0
Villa Panamericana|La Habana|23.1613|-82.30633|0
Villapol|La Habana|23.03333|-82.48529|0
Vista Alegre|La Habana|23.08308|-82.34176|0
Vista Hermosa|La Habana|22.95|-82.4|0
Vía Blanca|La Habana|23.10939|-82.32414|0
Vía Nomar|La Habana|23.09251|-82.28594|0
Víbora|La Habana|23.09387|-82.37191|23118
Víbora Park|La Habana|23.08105|-82.35448|23000
Wajay|La Habana|23.00308|-82.4238|0
XX Aniversario|La Habana|23.02323|-82.48877|0
Zamora|La Habana|23.08149|-82.43721|0
Zona Catorce|La Habana|23.16478|-82.26997|0
Zona Quatro|La Habana|23.16859|-82.28477|0
Zona Una|La Habana|23.17072|-82.28135|0
Zona Veintidós|La Habana|23.16914|-82.27645|0
Águila|La Habana|23.03333|-82.26667|0
Acosta|Las Tunas|20.95|-77.13333|0
Adam|Las Tunas|21.18139|-77.02|0
Adela|Las Tunas|20.91667|-77.23333|0
Adelaida Dos|Las Tunas|20.91147|-77.5834|0
Aguada|Las Tunas|21.18874|-76.58748|0
Aguada de Vázquez|Las Tunas|21.14344|-76.75783|0
Aguarás|Las Tunas|20.97784|-76.57632|0
Aguas Blancas|Las Tunas|20.92331|-77.11214|0
Aguilar|Las Tunas|21.22722|-77.05056|0
Albaflores|Las Tunas|21.00458|-77.43542|0
Alcalá|Las Tunas|21.01667|-76.8|0
Algodones|Las Tunas|20.92667|-77.50391|0
Alianza|Las Tunas|20.94789|-77.53196|0
Almendares|Las Tunas|21.20417|-77.02917|0
Almendro|Las Tunas|20.87625|-77.30797|0
Almendrón|Las Tunas|21.09028|-76.94315|0
Almiquí|Las Tunas|20.80974|-77.56492|0
Alto del Ciego|Las Tunas|20.85|-77.35|0
Alto del Estribo|Las Tunas|20.78865|-76.95162|0
Amancio|Las Tunas|20.82876|-77.5786|41523
Anacaona|Las Tunas|21.0153|-77.40043|0
Anguila|Las Tunas|21.06528|-76.61806|0
Arroyo Blanco|Las Tunas|21.03527|-76.4901|0
Arroyo Muerto|Las Tunas|20.91742|-76.79601|0
Arroyo del Estero|Las Tunas|20.71667|-77.68333|0
Arroyón|Las Tunas|21.1671|-76.42507|0
Arévalo|Las Tunas|21.13689|-77.04516|0
Asalto al Polvorín|Las Tunas|21.17857|-76.60046|0
Aurelio Boza|Las Tunas|21.28722|-77.07972|0
Avilés|Las Tunas|21.04978|-76.90105|0
Azanza|Las Tunas|21.18333|-76.9|0
Añiles|Las Tunas|20.91354|-77.13334|0
Babiney|Las Tunas|21.18921|-76.83256|0
Babiney Colorado|Las Tunas|20.88333|-77.61667|0
Barboloton|Las Tunas|21.0|-77.43333|0
Barranca|Las Tunas|20.90729|-76.96909|0
Barrio Azul|Las Tunas|20.94818|-76.81373|0
Bartle|Las Tunas|21.04974|-77.12273|0
Bazarales|Las Tunas|21.07297|-76.78733|0
Becerra|Las Tunas|20.98193|-76.87722|0
Becerra|Las Tunas|20.981|-76.87847|0
Bejuco|Las Tunas|21.0315|-77.11584|0
Bejuquero Dos|Las Tunas|21.12711|-76.41044|0
Bejuquero Uno|Las Tunas|21.14189|-76.41117|0
Bella Vista|Las Tunas|20.9045|-77.12232|0
Berrocal|Las Tunas|20.94629|-77.35349|0
Birama|Las Tunas|20.84556|-77.17762|0
Blanca Rosa|Las Tunas|20.91852|-76.84953|0
Blanquizar|Las Tunas|21.07056|-76.6375|0
Botijal|Las Tunas|20.87176|-77.62319|0
Bracito|Las Tunas|20.94359|-77.2158|0
Brinquito|Las Tunas|20.94122|-77.40923|0
Brito|Las Tunas|21.14823|-77.04599|0
Buena Vista|Las Tunas|20.83864|-76.98004|0
Buenaventura|Las Tunas|20.74889|-77.51361|0
Buenaventura|Las Tunas|20.81836|-77.50187|0
Buenavista|Las Tunas|20.85239|-76.71483|0
Caballero|Las Tunas|21.11667|-76.81667|0
Cabrera|Las Tunas|21.13333|-76.83333|0
Caimital|Las Tunas|21.16461|-76.99497|0
Calera|Las Tunas|21.14556|-76.36056|0
Calera Dos|Las Tunas|20.89001|-76.94908|0
Calera Uno|Las Tunas|20.89511|-76.96983|0
Calixto|Las Tunas|20.92017|-76.86973|0
Camaguarí|Las Tunas|21.24023|-77.10827|0
Camalote|Las Tunas|20.9|-77.18333|0
Camalote|Las Tunas|20.9|-77.16667|0
Camalote|Las Tunas|21.22153|-77.09116|0
Campbell|Las Tunas|21.11843|-76.89489|0
Campell|Las Tunas|21.11667|-76.8|0
Canales|Las Tunas|21.16194|-76.58083|0
Canario|Las Tunas|21.03333|-77.46667|0
Carmenate Tres|Las Tunas|20.88494|-76.79367|0
Cascarero|Las Tunas|21.18308|-76.51386|0
Cascorro|Las Tunas|20.82844|-77.09071|0
Caseta Tres|Las Tunas|20.91667|-77.4|0
Castañeda|Las Tunas|20.86667|-77.45|0
Casualidad|Las Tunas|20.9|-77.18333|0
Cayo Redondo|Las Tunas|20.83333|-77.31667|0
Cañada Honda|Las Tunas|20.88667|-76.69466|0
Cañal de Palma|Las Tunas|20.96667|-77.16667|0
Cecilia|Las Tunas|21.11861|-76.69528|0
Cenegal|Las Tunas|20.93276|-77.38023|0
Central|Las Tunas|21.09528|-76.59361|0
Centro Acopio El Sao|Las Tunas|21.02298|-77.45535|0
Cerita|Las Tunas|20.91667|-77.46667|0
Cerrecito Cayojo|Las Tunas|20.9245|-77.09195|0
Cerro de Caisimú|Las Tunas|21.12859|-76.96974|0
Chaparrita|Las Tunas|21.14854|-76.48087|0
Charco Largo|Las Tunas|21.04283|-76.65802|0
Cincuenta y Dos|Las Tunas|20.87899|-77.19416|0
Ciruelito|Las Tunas|20.85791|-77.06949|0
Claro el Jobo|Las Tunas|21.265|-76.95639|0
Claudio|Las Tunas|21.21243|-76.91064|0
Club Familiar|Las Tunas|20.93051|-76.9139|0
Collada|Las Tunas|21.08966|-76.93268|0
Colmena|Las Tunas|21.14992|-77.04424|0
Coloma Cuatro|Las Tunas|21.22518|-76.76015|0
Colombia|Las Tunas|20.98553|-77.42555|20096
Colonia Blanca|Las Tunas|21.11313|-76.60819|0
Colonia Habana|Las Tunas|21.18223|-77.0192|0
Colonia Lima|Las Tunas|20.98333|-77.2|0
Colorado|Las Tunas|20.8|-77.7|0
Colorado|Las Tunas|20.81667|-77.73333|0
Consuelo|Las Tunas|21.29805|-77.05649|0
Copey Dos|Las Tunas|21.20399|-76.42058|0
Copo del Chato|Las Tunas|21.03706|-76.58721|0
Cordero|Las Tunas|21.16331|-76.78987|0
Cordero|Las Tunas|21.16306|-76.79|0
Corea|Las Tunas|20.79969|-77.79194|0
Corojito|Las Tunas|20.90396|-77.44883|0
Corojito|Las Tunas|20.88333|-77.43333|0
Covadonga|Las Tunas|20.85329|-77.47788|0
Cristino|Las Tunas|21.20111|-77.075|0
Cruce La Negra|Las Tunas|21.06086|-76.79486|0
Cruce San Juan|Las Tunas|20.78773|-76.90918|0
Cruce de la Aguada|Las Tunas|21.13394|-76.74062|0
Cruz del Cedrón|Las Tunas|21.07516|-76.52929|0
Cuatro Caminos|Las Tunas|20.8175|-77.5025|0
Cuatro Caminos|Las Tunas|20.85998|-76.98596|0
Cuatro Caminos de la Playa|Las Tunas|20.83912|-77.35922|0
Cuatro Lugares|Las Tunas|21.23257|-76.82509|0
Cuatro Veredas|Las Tunas|21.11484|-76.5105|0
Cubitas|Las Tunas|20.86|-77.76249|0
Cupeyal|Las Tunas|21.10528|-76.70639|0
Cupeyal Dos|Las Tunas|21.09389|-76.70028|0
Cupeyal Uno|Las Tunas|21.10311|-76.73126|0
Delicias|Las Tunas|21.17492|-76.55835|0
Dieciséis de Abril|Las Tunas|20.83444|-77.62372|0
Diego|Las Tunas|21.22111|-77.09|0
Diego|Las Tunas|20.78403|-77.41525|0
Diego Felipe Dos|Las Tunas|21.07166|-76.84488|0
Diéguez|Las Tunas|21.16667|-76.88333|0
Doble Vía Leyva|Las Tunas|21.15333|-76.57413|0
Domínguez|Las Tunas|21.00094|-77.02695|0
Dormitorio|Las Tunas|20.77794|-77.06519|0
Dormitorio|Las Tunas|21.23443|-77.0152|0
Dos Hermanas|Las Tunas|20.88333|-77.18333|0
Dos Hermanos|Las Tunas|20.91476|-77.32904|0
Dosal|Las Tunas|21.15436|-76.91646|0
Dulce Nombre|Las Tunas|20.90799|-77.62096|0
Dumañuecos|Las Tunas|21.26573|-76.9744|0
Dumois|Las Tunas|21.0413|-77.03225|0
Ejercito de Cayojo|Las Tunas|20.9315|-77.08969|0
El Aguacate|Las Tunas|20.84472|-77.29822|0
El Anoncillo|Las Tunas|20.98333|-77.23333|0
El Arce|Las Tunas|20.85|-77.21667|0
El Baga|Las Tunas|20.82071|-77.38629|0
El Bledo|Las Tunas|20.94835|-76.70636|0
El Café|Las Tunas|20.9017|-77.15668|0
El Calabazar|Las Tunas|20.93333|-77.41667|0
El Canal|Las Tunas|21.1585|-76.45684|0
El Catorce|Las Tunas|20.93456|-77.52639|0
El Cidrón de Guaimarillo|Las Tunas|20.94417|-77.52361|0
El Cincuenta y Cinco|Las Tunas|20.88541|-77.18855|0
El Congo|Las Tunas|21.13889|-76.70661|0
El Corojo|Las Tunas|20.86667|-77.46667|0
El Corojo|Las Tunas|20.8422|-77.26953|0
El Corojo|Las Tunas|20.96942|-76.75727|0
El Crucero de Guamabo|Las Tunas|20.91667|-77.43333|0
El Cuarenta y Ocho Nuevo|Las Tunas|20.94009|-77.27898|0
El Cuatro|Las Tunas|20.92472|-77.2791|0
El Cupey|Las Tunas|21.2|-76.4|0
El Datil|Las Tunas|20.97985|-77.15891|0
El Descanso|Las Tunas|21.09198|-77.07248|0
El Destino|Las Tunas|20.88333|-77.7|0
El Diez de Macagua|Las Tunas|21.03063|-77.16186|0
El Diez y Seis|Las Tunas|20.9641|-77.51737|0
El Diez y nueve|Las Tunas|21.20459|-77.04557|0
El Doce|Las Tunas|20.91603|-77.25562|0
El Dos de Monte Fres|Las Tunas|20.90083|-77.36516|0
El Estribo|Las Tunas|20.81667|-77.35|0
El Fraile|Las Tunas|20.75|-77.30583|0
El Giro|Las Tunas|21.19489|-76.78648|0
El Grillo|Las Tunas|20.90531|-77.05513|0
El Guanábano|Las Tunas|21.28515|-76.91532|0
El Hábito|Las Tunas|20.92583|-77.56278|0
El Indio|Las Tunas|20.7686|-77.54748|0
El Itabo|Las Tunas|21.18436|-76.61349|0
El Jardín|Las Tunas|21.16804|-76.5087|0
El Jobo|Las Tunas|21.06917|-76.63996|0
El Junco|Las Tunas|21.0255|-76.61219|0
El Junco|Las Tunas|21.02056|-76.61472|0
El Junco|Las Tunas|20.71667|-77.75|0
El Junquito|Las Tunas|21.00747|-76.62423|0
El Lavado|Las Tunas|20.90475|-77.21838|0
El Maine|Las Tunas|21.06145|-76.55949|0
El Manglar|Las Tunas|20.75|-76.85|0
El Mango|Las Tunas|20.99693|-76.86537|0
El Manguito|Las Tunas|20.81691|-77.59919|0
El Mije|Las Tunas|21.3325|-77.12167|0
El Mijial|Las Tunas|21.08536|-76.69193|0
El Militar Dos|Las Tunas|21.17541|-76.62855|0
El Militar Uno|Las Tunas|21.18637|-76.61744|0
El Nueve|Las Tunas|20.87275|-77.28026|0
El Nueve de Macagua|Las Tunas|21.00896|-77.15375|0
El Níspero|Las Tunas|20.87628|-77.03604|0
El Número Cinco|Las Tunas|20.91667|-77.25|0
El Número Uno|Las Tunas|21.26993|-76.91932|0
El Ocujal|Las Tunas|21.03294|-77.21951|0
El Oriente|Las Tunas|21.09236|-77.03914|0
El Oriente|Las Tunas|20.81667|-77.4|0
El Palenque|Las Tunas|20.94646|-76.7401|0
El Paraíso|Las Tunas|20.82126|-77.7703|0
El Pinchazo|Las Tunas|20.92768|-76.85973|0
El Porvenir|Las Tunas|20.86667|-77.61667|0
El Previo|Las Tunas|21.11572|-76.492|0
El Quince|Las Tunas|20.95665|-77.51973|0
El Ranchuelo|Las Tunas|21.0|-77.05|0
El Recreo|Las Tunas|21.03042|-76.9932|0
El Retiro|Las Tunas|21.13305|-76.437|0
El Retiro|Las Tunas|20.76863|-77.41494|0
El Rincón|Las Tunas|20.93066|-76.91429|0
El Rincón|Las Tunas|21.25355|-77.03894|0
El Rincón|Las Tunas|21.16886|-76.55505|0
El Roble|Las Tunas|20.96739|-76.64194|0
El Roble|Las Tunas|21.12054|-76.76125|0
El Rosario|Las Tunas|20.93333|-77.41667|0
El Rosario|Las Tunas|20.91667|-77.65|0
El Río|Las Tunas|21.38333|-76.86667|0
El Sao|Las Tunas|21.01588|-77.45124|0
El Sesenta|Las Tunas|20.95379|-77.27994|0
El Silencio|Las Tunas|21.10986|-76.96117|0
El Socucho|Las Tunas|21.26444|-76.53843|0
El Tablon|Las Tunas|20.84567|-76.78159|0
El Taller|Las Tunas|20.88333|-77.15|0
El Tamarindo|Las Tunas|20.93296|-76.71168|0
El Tejar|Las Tunas|21.14993|-76.46213|0
El Toledano|Las Tunas|21.18333|-76.95|0
El Toledano|Las Tunas|21.04784|-76.47653|0
El Toro|Las Tunas|20.8|-77.71667|0
El Toro|Las Tunas|20.79444|-77.74361|0
El Torreón|Las Tunas|20.96028|-76.5991|0
El Treinta y Seis|Las Tunas|21.08105|-77.09509|0
El Triángulo|Las Tunas|21.16713|-76.53682|0
El Trompo|Las Tunas|21.17951|-76.36751|0
El Venero|Las Tunas|21.2966|-76.92083|0
El Viejo|Las Tunas|21.16306|-76.44222|0
El Yarey|Las Tunas|21.13|-76.69028|0
El Yonce|Las Tunas|21.18888|-76.42202|0
El Yunque|Las Tunas|21.05224|-77.24361|0
Elia|Las Tunas|20.98333|-77.43333|0
Elvira|Las Tunas|20.8|-77.73333|0
Entronque Carretera|Las Tunas|21.02191|-77.09724|0
Entronque Laguna|Las Tunas|21.0608|-77.08893|0
Entronque Lebanón|Las Tunas|21.04399|-77.09421|0
Entronque de Manatí|Las Tunas|21.05|-77.08333|0
Escalante|Las Tunas|20.96667|-77.26667|0
Esprague Uno|Las Tunas|21.17508|-76.83243|0
Estancia Vieja|Las Tunas|21.28333|-76.83333|0
Estancias Grandes|Las Tunas|20.79139|-76.86128|0
Estrada|Las Tunas|21.16161|-77.04183|0
Federal Número Dos|Las Tunas|20.83333|-77.43333|0
Federal Número Uno|Las Tunas|20.83333|-77.46667|0
Fleitas|Las Tunas|20.90301|-76.84349|0
Fleitas|Las Tunas|21.16326|-77.00824|0
Fonseca|Las Tunas|21.12528|-76.59806|0
Francisco|Las Tunas|20.82311|-77.58173|0
Fructuoso Rodríguez|Las Tunas|20.97793|-77.51285|0
Fundo de Guaimarillo|Las Tunas|20.93111|-77.52833|0
Fundo de Portillo|Las Tunas|20.91667|-77.58333|0
Gamboa|Las Tunas|20.7548|-77.03265|0
García|Las Tunas|21.09944|-76.60278|0
Gastón|Las Tunas|20.91793|-76.81039|0
Gastón Línea|Las Tunas|20.8813|-76.81662|0
Gayol|Las Tunas|21.14359|-76.75724|0
Ginebra|Las Tunas|21.09167|-76.59333|0
González|Las Tunas|21.14944|-76.6325|0
González|Las Tunas|21.08333|-76.88333|0
Gramal|Las Tunas|21.12984|-76.90372|0
Granja Omaja|Las Tunas|20.7428|-76.79886|0
Gratitud|Las Tunas|21.27972|-77.00083|0
Guabineyón Cinco|Las Tunas|21.19285|-76.69046|0
Guabineyón Dos|Las Tunas|21.15227|-76.67636|0
Guabineyón Ocho|Las Tunas|21.22163|-76.71524|0
Guamabo|Las Tunas|20.92843|-77.42227|0
Guanimarillo|Las Tunas|20.90101|-77.51517|0
Guanito|Las Tunas|21.23846|-76.79922|0
Guanito|Las Tunas|21.2416|-77.00652|0
Guarajal|Las Tunas|20.81525|-77.06283|0
Guaramanao|Las Tunas|20.93333|-77.15|0
Guaramanao|Las Tunas|20.9509|-77.10174|0
Guaranal|Las Tunas|21.15836|-76.38989|0
Guaranal|Las Tunas|21.15716|-76.39047|0
Guarijal|Las Tunas|20.78886|-77.34063|0
Guayabal|Las Tunas|20.70068|-77.60849|0
Guayabal|Las Tunas|20.7|-77.6|0
Guayabal|Las Tunas|21.17587|-76.9695|0
Guayacán|Las Tunas|21.19538|-76.41017|0
Guayacán Cinco|Las Tunas|21.21992|-76.41975|0
Guayacán Cuatro|Las Tunas|21.20978|-76.41034|0
Guayacán Seis|Las Tunas|21.2335|-76.4258|0
Guizacero|Las Tunas|20.96639|-77.50944|0
Gía Dos|Las Tunas|21.215|-76.78306|0
Gómez|Las Tunas|21.02861|-76.56028|0
Gómez|Las Tunas|20.85|-77.15|0
Güiro Uno|Las Tunas|21.00526|-76.65755|0
Hambre Vieja|Las Tunas|21.17717|-77.09782|0
Hato Viejo|Las Tunas|20.79111|-77.55417|0
Hechevarría|Las Tunas|21.01667|-77.08333|0
Hijo|Las Tunas|21.16667|-77.0|0
Infante|Las Tunas|21.1594|-77.00749|0
Ingenio Grande|Las Tunas|20.9|-77.36667|0
Ingenito Limpiones|Las Tunas|20.88333|-77.38333|0
Itabo Afuera|Las Tunas|21.17194|-76.38785|0
Jamaica|Las Tunas|21.16667|-76.45|0
Jesús Menéndez|Las Tunas|21.16153|-76.4777|51002
Jiquí Picado|Las Tunas|20.99773|-76.63067|0
Jobabito|Las Tunas|21.03663|-77.20401|0
Jobabo|Las Tunas|20.90981|-77.28454|49403
Jobabo Dos|Las Tunas|20.86667|-77.28333|0
Juan Cruz|Las Tunas|21.11667|-76.8|0
Juan Sáez|Las Tunas|21.07455|-76.48607|0
Juan Sáez|Las Tunas|21.10222|-76.51194|0
Juan Sáez|Las Tunas|21.10833|-76.47889|0
Júcaro Número Dos|Las Tunas|21.02861|-76.70583|0
Júcaro Once|Las Tunas|21.03519|-76.7299|0
Kilómetro Dieciocho|Las Tunas|21.20648|-77.03742|0
Kilómetro Dieciocho|Las Tunas|20.97393|-77.51334|0
Kilómetro Diez|Las Tunas|20.9089|-77.5394|0
Kilómetro Seis|Las Tunas|20.87293|-77.55414|0
Kilómetro Seis|Las Tunas|20.9313|-77.00847|0
Kilómetro Veinticuatro|Las Tunas|21.18041|-77.07892|0
Kilómetro Veintidós|Las Tunas|21.20051|-77.07436|0
La Aita|Las Tunas|21.28711|-76.98515|0
La Anacahuita|Las Tunas|21.0766|-76.89707|0
La Anacahuita|Las Tunas|21.02528|-77.14704|0
La Angelita|Las Tunas|21.15856|-76.35371|0
La Anguila|Las Tunas|21.08726|-76.62299|0
La Bermeja|Las Tunas|20.74993|-76.93212|0
La Bija|Las Tunas|21.30209|-76.99001|0
La Blanca|Las Tunas|21.24601|-77.04005|0
La Boca Playa|Las Tunas|21.18147|-76.54488|0
La Bomba|Las Tunas|21.148|-76.60652|0
La Botija|Las Tunas|20.86195|-76.93583|0
La Breñosa|Las Tunas|21.04175|-76.78541|0
La Cadena|Las Tunas|21.1675|-76.5303|0
La Camagüeyana|Las Tunas|20.92244|-77.42528|0
La Campana|Las Tunas|21.13575|-76.84571|0
La Cana|Las Tunas|21.15|-76.83333|0
La Canoa|Las Tunas|20.99211|-76.96193|0
La Canoa|Las Tunas|20.97172|-77.11514|0
La Cantera|Las Tunas|21.31397|-76.97287|0
La Caoba|Las Tunas|20.76464|-77.49498|0
La Caoba|Las Tunas|21.06445|-76.69069|0
La Caobilla|Las Tunas|20.92556|-77.31222|0
La Caridad|Las Tunas|20.87615|-77.3258|0
La Caridad|Las Tunas|21.21|-77.02778|0
La Caridad|Las Tunas|20.99172|-76.53904|0
La Caridad de Caobilla|Las Tunas|20.92556|-77.31222|0
La Carretera|Las Tunas|20.84211|-77.5812|0
La Caña|Las Tunas|20.91667|-77.21667|0
La Ceiba|Las Tunas|20.9745|-77.05748|0
La Ceiba|Las Tunas|21.14102|-76.58044|0
La Ceiba|Las Tunas|20.91889|-76.83589|0
La Ceiba Uno|Las Tunas|20.75457|-77.53715|0
La Chela|Las Tunas|21.08437|-76.57463|0
La Cieneguita|Las Tunas|21.21667|-76.95|0
La Ciguapa|Las Tunas|20.87663|-76.84156|0
La Concepción|Las Tunas|20.92843|-77.35467|0
La Conga|Las Tunas|21.01544|-76.93923|0
La Cruz|Las Tunas|20.83334|-77.51079|0
La Cuaba|Las Tunas|20.96187|-76.61907|0
La Cuadrillera|Las Tunas|20.78261|-76.91427|0
La Cubanita|Las Tunas|21.25521|-76.86284|0
La Cubita|Las Tunas|20.9|-77.35|0
La Demolida|Las Tunas|21.13013|-76.58021|0
La Demolida|Las Tunas|21.14028|-76.55667|0
La Deseada|Las Tunas|21.15125|-76.43797|0
La Dichosa|Las Tunas|21.09805|-77.0868|0
La División|Las Tunas|21.12765|-76.79021|0
La Emilia|Las Tunas|20.88923|-77.3358|0
La Escondida|Las Tunas|20.86197|-77.03249|0
La Escondida|Las Tunas|20.95139|-76.68524|0
La Escondida Norte|Las Tunas|21.09606|-76.4676|0
La Esperanza|Las Tunas|20.85|-77.6|0
La Esperanza|Las Tunas|20.81972|-77.53333|0
La Esperanza|Las Tunas|20.87218|-77.15221|0
La Esperanza|Las Tunas|21.00356|-76.75679|0
La Esperanza|Las Tunas|20.95203|-76.85358|0
La Espirituana|Las Tunas|20.80887|-77.5412|0
La Espirituana|Las Tunas|20.8|-77.5|0
La Estrella|Las Tunas|20.80246|-77.59043|0
La Estrella|Las Tunas|20.81667|-77.03333|0
La Estrella|Las Tunas|20.7981|-77.02596|0
La Farola|Las Tunas|21.11218|-76.63686|0
La Fe|Las Tunas|21.38722|-77.05472|0
La Galera|Las Tunas|21.13157|-76.36045|0
La Georgina|Las Tunas|20.82854|-77.42279|0
La Gerónima Dos|Las Tunas|21.1051|-76.69132|0
La Gerónima Tres|Las Tunas|21.1011|-76.69149|0
La Gerónima Uno|Las Tunas|21.11151|-76.69102|0
La Gloria|Las Tunas|20.79426|-77.63051|0
La Grúa|Las Tunas|21.14717|-76.61768|0
La Guabina|Las Tunas|21.1383|-76.6757|0
La Guanaja|Las Tunas|21.14556|-76.65945|0
La Guanita|Las Tunas|21.30181|-77.01637|0
La Guanábana|Las Tunas|20.8378|-76.99959|0
La Guinea|Las Tunas|21.17075|-76.92265|0
La Güira|Las Tunas|21.21667|-76.9|0
La Herradura|Las Tunas|21.27485|-76.43744|0
La Horqueta|Las Tunas|21.15621|-76.63009|0
La Hoz|Las Tunas|21.16667|-76.88333|0
La Irma|Las Tunas|21.06905|-77.0613|0
La Isla|Las Tunas|21.1838|-76.35567|0
La Jagua|Las Tunas|21.09541|-76.60982|0
La Jatia|Las Tunas|20.77086|-76.73393|0
La Jibarera|Las Tunas|20.99017|-77.10878|0
La Jibarera Nueva|Las Tunas|21.00734|-77.07622|0
La Jibarera Vieja|Las Tunas|21.00197|-77.08179|0
La Julia|Las Tunas|20.9|-77.63333|0
La Julia|Las Tunas|21.14255|-77.09289|0
La Julia|Las Tunas|20.96077|-77.42573|0
La Julia|Las Tunas|21.13305|-76.61829|0
La Julita|Las Tunas|21.29544|-76.96042|0
La Jía|Las Tunas|21.1319|-76.58846|0
La Jía Dos|Las Tunas|21.2148|-76.78256|0
La Jíbara|Las Tunas|21.27577|-76.69988|0
La Laguna|Las Tunas|20.81349|-76.8296|0
La Larga|Las Tunas|20.92978|-76.92948|0
La Lima|Las Tunas|20.9704|-76.701|0
La Lisia|Las Tunas|21.22234|-76.75913|0
La Loma|Las Tunas|20.86537|-76.90381|0
La Lomita|Las Tunas|20.82792|-77.60013|0
La Macagua|Las Tunas|21.04587|-76.50572|0
La Margarita|Las Tunas|21.00666|-77.23835|0
La María Luisa|Las Tunas|21.07905|-76.61037|0
La Matilde|Las Tunas|20.83654|-77.63499|0
La Minerva|Las Tunas|20.88554|-77.11703|0
La Montañesa|Las Tunas|20.98778|-77.51167|0
La Morena|Las Tunas|21.20941|-76.61561|0
La Mula|Las Tunas|20.91667|-77.15|0
La Olema|Las Tunas|20.80521|-77.65807|0
La Oriental|Las Tunas|20.78333|-77.6|0
La Palma|Las Tunas|21.18617|-76.34964|0
La Paloma|Las Tunas|21.17555|-76.37853|0
La Pedrera|Las Tunas|21.15001|-76.57425|0
La Pedrera|Las Tunas|21.15354|-76.57427|0
La Pensativa|Las Tunas|21.15067|-76.34924|0
La Perla|Las Tunas|20.90081|-77.64204|0
La Peñita|Las Tunas|20.83333|-77.28333|0
La Piedra|Las Tunas|20.90929|-76.92573|0
La Piedra|Las Tunas|21.13168|-76.49809|0
La Posta|Las Tunas|20.82641|-76.89944|0
La Quinta|Las Tunas|20.85085|-76.87983|0
La Reforma|Las Tunas|21.07484|-76.60155|0
La Revoltosa|Las Tunas|20.96667|-77.18333|0
La Riselda|Las Tunas|20.83942|-77.74663|0
La Rosa|Las Tunas|21.23333|-76.81667|0
La Rosa|Las Tunas|20.81339|-76.99717|0
La Rosita|Las Tunas|20.84394|-77.56577|0
La Santa|Las Tunas|21.0635|-76.89985|0
La Torcaza|Las Tunas|21.21023|-76.33242|0
La Trocha|Las Tunas|21.16763|-76.51822|0
La Tulita|Las Tunas|20.80621|-77.68405|0
La Unión|Las Tunas|20.85|-77.13333|0
La Unión|Las Tunas|20.86053|-77.5911|0
La Vega|Las Tunas|21.04888|-76.49233|0
La Vega|Las Tunas|20.88459|-77.40485|0
La Vega|Las Tunas|21.2263|-77.05488|0
La Veguita|Las Tunas|21.04542|-76.9324|0
La Victoria|Las Tunas|20.92199|-77.30062|0
La Victoria|Las Tunas|21.28869|-76.97541|0
La Yaya|Las Tunas|21.1325|-76.42111|0
La Yaya|Las Tunas|21.12404|-76.37878|0
La Yaya|Las Tunas|21.12354|-76.37857|0
La Yolanda|Las Tunas|21.01492|-77.23099|0
La Zorra|Las Tunas|20.92083|-77.34407|0
Laguna Blanca|Las Tunas|21.24221|-76.4241|0
Laguna de Naranjito|Las Tunas|21.1|-76.8|0
Laguna de Varona|Las Tunas|21.07189|-76.94725|0
Lajas|Las Tunas|20.91667|-77.11667|0
Lajitas|Las Tunas|20.91296|-77.12391|0
Lala|Las Tunas|20.81472|-77.67806|0
Las Arenas|Las Tunas|20.84685|-76.90028|0
Las Barrancas|Las Tunas|20.98333|-77.28333|0
Las Bolas|Las Tunas|20.88226|-77.63258|0
Las Caballerías|Las Tunas|20.98531|-77.2619|0
Las Canoas|Las Tunas|20.78333|-77.21667|0
Las Catalinas|Las Tunas|20.86072|-77.62671|0
Las Catalinas|Las Tunas|21.22309|-77.07228|0
Las Coloradas|Las Tunas|20.73333|-76.76667|0
Las Coloradas|Las Tunas|20.84525|-76.71621|0
Las Conchitas|Las Tunas|20.93632|-77.33739|0
Las Cruces|Las Tunas|20.96667|-77.13333|0
Las Cruces|Las Tunas|20.81667|-77.48333|0
Las Delicias|Las Tunas|20.81675|-77.54259|0
Las Delicias|Las Tunas|20.91552|-77.12692|0
Las Delicias|Las Tunas|20.95263|-77.4202|0
Las Estancias|Las Tunas|20.8324|-76.87178|0
Las Flores|Las Tunas|21.10359|-77.0283|0
Las Gordas|Las Tunas|20.97233|-77.3891|0
Las Gordas|Las Tunas|20.96667|-77.4|0
Las Jías|Las Tunas|20.95952|-77.45346|0
Las Maboas|Las Tunas|20.74645|-77.58168|0
Las Margaritas|Las Tunas|20.90353|-77.10832|0
Las Margaritas|Las Tunas|21.2342|-77.02321|0
Las Margaritas|Las Tunas|20.94229|-76.93374|0
Las Marías|Las Tunas|21.21603|-76.82314|0
Las Marías|Las Tunas|20.84959|-77.59991|0
Las Marías|Las Tunas|21.14789|-76.9151|0
Las Marías|Las Tunas|21.15805|-76.49986|0
Las Mercedes|Las Tunas|21.19995|-77.06805|0
Las Mercedes|Las Tunas|20.87892|-77.16536|0
Las Merceditas|Las Tunas|20.82157|-77.25893|0
Las Minas de Samalloa|Las Tunas|21.03417|-77.19639|0
Las Nuevas|Las Tunas|21.24129|-76.38702|0
Las Parras|Las Tunas|20.8883|-76.73019|0
Las Pelonas Primera|Las Tunas|20.90215|-77.02018|0
Las Pelonas Segunda|Las Tunas|20.89254|-77.03112|0
Las Peloncitas|Las Tunas|20.86089|-77.00795|0
Las Pelúas|Las Tunas|21.22308|-76.95812|0
Las Pulgas|Las Tunas|20.94437|-77.63662|0
Las Tablas|Las Tunas|20.919|-77.05745|0
Las Tapas|Las Tunas|21.21872|-76.35517|0
Las Tasajeras|Las Tunas|21.30972|-77.05389|0
Las Tejas|Las Tunas|21.23333|-76.36667|0
Las Tunas|Las Tunas|20.93444|-77.52472|0
Las Tunas|Las Tunas|20.96135|-76.95192|203684
Las Tunas de Guaimarillo|Las Tunas|20.9175|-77.51556|0
Lasa Dos|Las Tunas|21.17966|-76.46066|0
Laura|Las Tunas|21.27142|-77.01368|0
Laura|Las Tunas|21.02355|-77.22095|0
Lavado Dos|Las Tunas|20.83333|-77.26667|0
Lavado Sur|Las Tunas|20.86667|-77.26667|0
Laviste|Las Tunas|21.10413|-76.77214|0
Leningrado|Las Tunas|20.96275|-77.38604|0
Leviste|Las Tunas|21.10432|-76.7726|0
Leña|Las Tunas|21.15028|-76.35222|0
Libertad|Las Tunas|21.16142|-76.40505|0
Limones|Las Tunas|21.01667|-77.23333|0
Limones|Las Tunas|20.88769|-76.85372|0
Limón Dulce|Las Tunas|20.97882|-77.33637|0
Llarena|Las Tunas|21.16472|-76.60556|0
Lolita|Las Tunas|20.85|-77.73333|0
Loma Alta|Las Tunas|20.82469|-77.32464|0
Loma Alta|Las Tunas|21.14187|-76.34323|0
Loma Azul|Las Tunas|21.01012|-77.12451|0
Loma Blanca|Las Tunas|20.86667|-77.21667|0
Loma Blanca|Las Tunas|21.16833|-76.54722|0
Loma Colorada|Las Tunas|21.06058|-76.51237|0
Loma La Yolanda|Las Tunas|21.02444|-77.23528|0
Loma Quemada|Las Tunas|20.92866|-77.03284|0
Loma de los Comunistas|Las Tunas|20.99188|-77.44955|0
Lora|Las Tunas|21.16895|-76.41159|0
Loreto|Las Tunas|21.10194|-77.10722|0
Loreto|Las Tunas|20.85242|-77.33888|0
Loreto Dos|Las Tunas|21.10225|-77.12843|0
Los Apóstoles|Las Tunas|21.36233|-76.81421|0
Los Asientos|Las Tunas|20.92722|-76.70694|0
Los Barreras|Las Tunas|21.13314|-76.71289|0
Los Cocos|Las Tunas|21.18333|-76.76667|0
Los Cocos|Las Tunas|20.76352|-77.39625|0
Los Coquitos|Las Tunas|20.87635|-76.72599|0
Los Coquitos|Las Tunas|20.97971|-76.65724|0
Los Coquitos Siguaraya|Las Tunas|21.12198|-76.66831|0
Los Dolores|Las Tunas|21.06604|-77.22774|0
Los Guayos|Las Tunas|20.92023|-76.7225|0
Los Güiros|Las Tunas|21.01985|-76.65559|0
Los Hoyos|Las Tunas|21.07664|-76.51081|0
Los Indios|Las Tunas|21.01611|-76.54806|0
Los Mameyes|Las Tunas|21.37178|-77.05674|0
Los Pedernales|Las Tunas|20.88333|-77.53333|0
Los Pericos|Las Tunas|20.85785|-77.50685|0
Los Ranchos|Las Tunas|20.8|-77.58333|0
Los Saos|Las Tunas|20.95|-77.25|0
Los Sitios|Las Tunas|20.9|-77.3|0
Los Unidos|Las Tunas|20.88449|-77.43578|0
Los Yayales|Las Tunas|21.2002|-76.84463|0
Los Ángeles|Las Tunas|20.93222|-77.64972|0
Los Ángeles|Las Tunas|20.88333|-77.63333|0
Los Ángeles|Las Tunas|20.86806|-76.97694|0
Los Ángeles Dos|Las Tunas|21.19197|-76.79035|0
Macagua|Las Tunas|20.98333|-77.15|0
Macagua Cuatro|Las Tunas|20.98354|-77.19674|0
Macagua Número Seis|Las Tunas|20.96667|-77.16667|0
Macagua Ocho|Las Tunas|20.99819|-77.15033|0
Macagua Siete|Las Tunas|20.9897|-77.1575|0
Macedonio|Las Tunas|21.21986|-76.93894|0
Macuto|Las Tunas|21.11667|-76.88333|0
Macuto Tres|Las Tunas|21.10917|-76.87833|0
Madera|Las Tunas|20.83688|-77.15995|0
Majibacoa|Las Tunas|20.90264|-76.77823|0
Managua|Las Tunas|21.1017|-76.94953|0
Manantiales|Las Tunas|20.98639|-76.76306|0
Manatí|Las Tunas|21.31117|-76.93456|13278
Manatí Uno|Las Tunas|21.26623|-76.83624|0
Mancebo|Las Tunas|21.22444|-77.06111|0
Manduley|Las Tunas|20.88272|-76.82607|0
Maniabón|Las Tunas|21.12079|-76.65764|0
Manicaragua|Las Tunas|21.03333|-77.01667|0
Manicaragua|Las Tunas|21.03333|-77.0|0
Manuel|Las Tunas|21.17417|-76.64|0
Manzanillo Adentro|Las Tunas|21.1|-76.91667|0
Marañón|Las Tunas|21.24895|-76.78555|0
Marañón Uno|Las Tunas|21.24986|-76.7856|0
Marchan|Las Tunas|21.23092|-76.70937|0
Mario|Las Tunas|21.22222|-77.07306|0
Mariátegui|Las Tunas|21.12588|-76.89962|0
Martínez Uno|Las Tunas|20.99133|-76.70965|0
Martínillo|Las Tunas|20.86855|-77.10564|0
María Quince|Las Tunas|20.9949|-76.67745|0
Masbel|Las Tunas|21.14515|-76.71924|0
Mascota Polier|Las Tunas|21.30067|-77.03261|0
Mascota Polier|Las Tunas|21.30054|-77.03294|0
Mastrapa|Las Tunas|21.10848|-77.05427|0
Mejilla|Las Tunas|21.28333|-77.06667|0
Mejías|Las Tunas|20.94389|-77.1149|0
Melilla|Las Tunas|21.28806|-77.07667|0
Mendizabal|Las Tunas|21.1475|-76.48944|0
Mendoza Doce|Las Tunas|21.25193|-76.82385|0
Meneses|Las Tunas|21.06456|-76.53018|0
Meriño|Las Tunas|21.12661|-76.98748|0
Mesa Cuatro|Las Tunas|21.19742|-76.86872|0
Mesa Seis|Las Tunas|21.22397|-76.88077|0
Miguel Ángel|Las Tunas|21.17833|-77.08|0
Milligan|Las Tunas|21.11667|-76.98333|0
Miranda|Las Tunas|21.15|-76.85|0
Molinet|Las Tunas|21.04652|-76.8037|0
Mono Ciego|Las Tunas|21.37511|-76.81902|0
Montalvo|Las Tunas|21.15944|-76.3875|0
Monte Federal|Las Tunas|20.75406|-77.45736|0
Monte Fresco|Las Tunas|20.90162|-77.36442|0
Monte Grande|Las Tunas|20.81925|-76.86278|0
Monte Guairajal|Las Tunas|20.78333|-77.33333|0
Munoz|Las Tunas|20.86986|-76.94148|0
Naranjales|Las Tunas|20.96663|-76.66775|0
Naranjo|Las Tunas|21.02895|-76.81205|0
Naranjo|Las Tunas|20.90854|-76.78291|0
Niguas|Las Tunas|20.78848|-76.76839|0
Nueve Palmas|Las Tunas|21.12354|-76.68288|0
Nuevo de Monte Fresco|Las Tunas|20.92083|-77.35361|0
Ojito de Agua|Las Tunas|20.91667|-77.15|0
Ojo de Agua|Las Tunas|21.00694|-76.7225|0
Ojo de Agua|Las Tunas|20.96794|-77.12672|0
Ojo de Agua|Las Tunas|20.77436|-76.90188|0
Ojo de Agua|Las Tunas|20.91635|-77.06509|0
Omaja|Las Tunas|20.83845|-76.74457|0
Ortiz Uno|Las Tunas|21.18912|-76.71464|0
Pacheco|Las Tunas|21.0956|-76.94295|0
Palancón Gallinera|Las Tunas|20.97721|-76.90908|0
Palma Picada|Las Tunas|21.03833|-76.55389|0
Palmarito|Las Tunas|20.9|-77.08333|0
Palmarito|Las Tunas|21.01329|-76.8426|0
Palmarito|Las Tunas|20.88762|-76.97534|0
Palmarito|Las Tunas|21.07115|-77.11028|0
Palmira|Las Tunas|21.19367|-76.84611|0
Palo Hueco|Las Tunas|21.12969|-76.42118|0
Palo Seco|Las Tunas|20.8027|-77.28095|0
Parada|Las Tunas|21.17583|-76.62912|0
Paradero Domínguez|Las Tunas|21.0|-77.03333|0
Parnaso|Las Tunas|20.92587|-76.96378|0
Pasa de Pata|Las Tunas|21.13331|-76.53663|0
Paso Pata|Las Tunas|21.14709|-76.49418|0
Peladero|Las Tunas|21.0582|-76.88221|0
Permuy|Las Tunas|21.2|-76.9|0
Pernas|Las Tunas|21.20278|-77.05611|0
Peña Cinco|Las Tunas|21.22811|-76.38787|0
Peña Cuatro|Las Tunas|21.21342|-76.38173|0
Peña Dos|Las Tunas|21.19362|-76.3732|0
Peña Uno|Las Tunas|21.18443|-76.36944|0
Picanes|Las Tunas|21.18907|-76.92969|0
Piedra Hueca|Las Tunas|21.05804|-76.73528|0
Piedra Imán|Las Tunas|20.93333|-77.23333|0
Pilón|Las Tunas|21.15|-77.06667|0
Pintado|Las Tunas|20.99278|-76.64639|0
Pisa Bonito|Las Tunas|20.95667|-77.51611|0
Pital|Las Tunas|21.06749|-76.42183|0
Piña|Las Tunas|21.21553|-76.93071|0
Piña|Las Tunas|21.11417|-76.60222|0
Plan Lechero|Las Tunas|21.16301|-76.63182|0
Plan Seco|Las Tunas|21.16079|-76.53645|0
Platanal|Las Tunas|21.2|-76.41667|0
Platería|Las Tunas|21.08339|-76.4277|0
Playa Covarrubias|Las Tunas|21.35045|-76.66097|0
Playa Habanero|Las Tunas|20.69993|-77.40545|0
Playa La Boca|Las Tunas|21.45427|-76.93756|0
Playa La Llanita|Las Tunas|21.26698|-76.52301|0
Playa Las Bocas|Las Tunas|21.26059|-76.53392|0
Playa Los Pino|Las Tunas|21.36367|-76.92894|0
Playa Sabana La Mar|Las Tunas|21.30284|-76.89722|0
Playa la Herradura|Las Tunas|21.27528|-76.43722|0
Playuela|Las Tunas|20.92823|-76.75879|0
Playuela|Las Tunas|20.96792|-76.75925|0
Portillo|Las Tunas|20.88333|-77.58333|0
Potos|Las Tunas|20.81631|-77.1848|0
Potosí Viejo|Las Tunas|20.80639|-77.18389|0
Pozo Blanco|Las Tunas|21.20021|-76.35716|0
Pozo Jagüey|Las Tunas|20.88639|-76.69306|0
Pozo Prieto|Las Tunas|21.22099|-76.73584|0
Pozo Salado|Las Tunas|20.85069|-77.03711|0
Primativa|Las Tunas|20.86667|-77.31667|0
Providencia Cuatro|Las Tunas|20.98225|-76.79386|0
Pueblo Nuevo|Las Tunas|21.03174|-77.20976|0
Pueblo Nuevo de Monte Fresco|Las Tunas|20.92083|-77.35361|0
Puerta Prieta|Las Tunas|20.78961|-77.41339|0
Puerto Carúpano|Las Tunas|21.22636|-76.54019|0
Puerto Carúpano|Las Tunas|21.225|-76.54167|0
Puerto Manatí|Las Tunas|21.36233|-76.82556|0
Puerto Padre|Las Tunas|21.19594|-76.60351|76838
Punta Brava|Las Tunas|20.834|-77.55876|0
Punta Carenero|Las Tunas|21.25|-76.53333|0
Pupos|Las Tunas|21.14444|-76.35111|0
Pérez|Las Tunas|21.16667|-77.0|0
Pérez|Las Tunas|20.93408|-76.8274|0
Quimbambas|Las Tunas|20.86667|-77.18333|0
Rabel|Las Tunas|20.9362|-76.85622|0
Ramírez|Las Tunas|20.86163|-77.2057|0
Redención|Las Tunas|21.08673|-76.42156|0
Redención|Las Tunas|21.05944|-76.44583|0
Reforma|Las Tunas|20.93533|-77.18668|0
Regil|Las Tunas|21.01667|-77.45|0
Reparación Bracito|Las Tunas|20.9477|-77.19155|0
Resignación|Las Tunas|20.93333|-76.91667|0
Reyes|Las Tunas|21.01667|-76.9|0
Riecito|Las Tunas|21.13333|-76.96667|0
Rinconcito|Las Tunas|20.82749|-77.05791|0
Rincón|Las Tunas|20.92916|-76.90468|0
Rivero|Las Tunas|20.95|-77.18333|0
Robotham|Las Tunas|20.88972|-76.71166|0
Rojas|Las Tunas|21.1067|-76.44085|0
Ronda|Las Tunas|21.22389|-77.07278|0
Roque|Las Tunas|20.93333|-77.28333|0
Roselló|Las Tunas|20.92906|-77.01962|0
Río Abajo|Las Tunas|20.84395|-76.83628|0
Río Blanco|Las Tunas|21.04537|-76.8563|0
Río Grande|Las Tunas|20.9|-77.21667|0
Rústico Diecisiete|Las Tunas|21.11458|-76.67276|0
Sabana Grande|Las Tunas|20.89449|-76.74528|0
Sabana de Guillén|Las Tunas|20.95|-76.81667|0
Sabanalamar|Las Tunas|21.29437|-76.92029|0
Sabanalamar|Las Tunas|21.29167|-76.91917|0
Sabanilla|Las Tunas|20.81336|-76.91392|0
Sabanita|Las Tunas|20.98333|-77.11667|0
Sabanita|Las Tunas|21.29528|-77.0125|0
Sabanita|Las Tunas|20.84472|-77.12369|0
Sabanita|Las Tunas|21.09898|-77.01316|0""",
        """Saca Tierra|Las Tunas|21.12572|-76.46109|0
Salgacero|Las Tunas|21.03697|-76.60075|0
San Agustín|Las Tunas|21.13898|-77.11041|0
San Agustín del Jato|Las Tunas|20.79905|-76.8024|0
San Alberto|Las Tunas|20.89263|-77.58756|0
San Antonio|Las Tunas|20.9062|-77.11555|0
San Antonio|Las Tunas|20.9|-77.3|0
San Antonio|Las Tunas|21.05802|-76.59913|0
San Aurelio|Las Tunas|21.25694|-77.065|0
San Carlos|Las Tunas|20.76869|-77.73256|0
San Cirilo|Las Tunas|20.83333|-77.7|0
San Cristóbal|Las Tunas|21.09412|-76.40819|0
San Cristóbal|Las Tunas|21.0954|-76.40899|0
San Felipe|Las Tunas|20.85169|-77.71826|0
San Francisco|Las Tunas|20.95|-77.28333|0
San Francisco|Las Tunas|20.81667|-77.73333|0
San Francisco|Las Tunas|21.1503|-76.70062|0
San Félix|Las Tunas|21.12339|-76.69838|0
San Gerónimo|Las Tunas|21.0528|-77.02331|0
San Gregorio|Las Tunas|20.93054|-76.98696|0
San Jacinto|Las Tunas|20.98333|-77.5|0
San Jacinto|Las Tunas|20.98333|-77.46667|0
San Joaquín|Las Tunas|20.90816|-77.44224|0
San Joaquín|Las Tunas|20.78236|-76.92219|0
San Jorge|Las Tunas|20.81469|-77.7685|0
San José|Las Tunas|21.3|-76.95|0
San José|Las Tunas|20.98333|-77.11667|0
San José|Las Tunas|20.83672|-76.98162|0
San José|Las Tunas|20.8|-77.65|0
San José|Las Tunas|20.86912|-77.43466|0
San José|Las Tunas|20.83282|-76.91079|0
San José de La Plata|Las Tunas|20.9676|-77.2265|0
San José de Yáquimo|Las Tunas|20.78333|-77.65|0
San Juan|Las Tunas|21.11593|-76.44974|0
San Juan|Las Tunas|20.88263|-76.91146|0
San Juan de Dios|Las Tunas|20.9|-77.61667|0
San Julián|Las Tunas|21.0065|-76.56919|0
San Luis|Las Tunas|21.03549|-77.00124|0
San Luis|Las Tunas|21.13172|-76.65379|0
San Manuel|Las Tunas|21.29722|-77.05611|0
San Manuel|Las Tunas|21.13616|-76.60643|0
San Martín|Las Tunas|20.96028|-77.54556|0
San Martín|Las Tunas|21.36172|-77.11986|0
San Martín|Las Tunas|21.0108|-76.5438|0
San Martín Cinco|Las Tunas|20.99713|-76.5693|0
San Miguel|Las Tunas|20.92518|-77.64504|0
San Miguel Uno|Las Tunas|21.23381|-76.83879|0
San Miguel de Manatí|Las Tunas|21.225|-76.88056|0
San Miguel del Junco|Las Tunas|20.77872|-77.80101|0
San Nicolás|Las Tunas|20.85471|-77.457|0
San Nicolás|Las Tunas|20.86667|-77.38333|0
San Pablo|Las Tunas|21.31667|-76.96667|0
San Pedro|Las Tunas|21.09118|-76.54929|0
San Pedro de Maniabón|Las Tunas|21.07333|-76.52694|0
San Rafael|Las Tunas|21.06667|-76.98333|0
San Rafael|Las Tunas|20.85|-77.3|0
San Rafael|Las Tunas|20.98593|-76.54945|0
San Rafael Dos|Las Tunas|20.91145|-77.41992|0
San Rafael Tres|Las Tunas|20.88998|-77.43356|0
San Rafael Uno|Las Tunas|20.91175|-77.40465|0
San Ramón|Las Tunas|21.25601|-76.98853|0
San Ramón|Las Tunas|21.14751|-76.63811|0
San Roque|Las Tunas|21.10744|-76.84673|0
San Salvador|Las Tunas|21.39944|-77.06778|0
San Salvador Dos|Las Tunas|21.40408|-77.07989|0
San Vicente|Las Tunas|20.9|-77.11667|0
Santa Amalia|Las Tunas|20.78835|-77.66214|0
Santa Ana|Las Tunas|20.853|-77.42074|0
Santa Ana de Manatí|Las Tunas|21.24139|-77.11222|0
Santa Bárbara|Las Tunas|21.10177|-76.61033|0
Santa Bárbara|Las Tunas|21.10175|-76.61035|0
Santa Catalina|Las Tunas|20.86667|-77.61667|0
Santa Clara|Las Tunas|20.85|-77.73333|0
Santa Efigenia|Las Tunas|20.95|-77.38333|0
Santa Elena|Las Tunas|20.96667|-77.05|0
Santa Elena|Las Tunas|20.78241|-77.36138|0
Santa Fe|Las Tunas|21.09816|-76.58756|0
Santa Flora|Las Tunas|20.99498|-76.58327|0
Santa Gertrudis|Las Tunas|20.92461|-77.4792|0
Santa Gertrudis|Las Tunas|20.99633|-77.2522|0
Santa Inés|Las Tunas|21.07204|-77.0391|0
Santa Isabel|Las Tunas|21.01154|-76.82389|0
Santa Isabel Uno|Las Tunas|21.23145|-76.70068|0
Santa Juliana|Las Tunas|20.98333|-76.98333|0
Santa Librada|Las Tunas|20.91633|-76.99483|0
Santa Lucía|Las Tunas|21.01667|-77.4|0
Santa Lucía|Las Tunas|20.98333|-77.41667|0
Santa Maria Dos|Las Tunas|21.14373|-76.57942|0
Santa Marta|Las Tunas|20.9977|-76.66066|0
Santa María|Las Tunas|21.03661|-76.90253|0
Santa María|Las Tunas|21.09192|-76.57663|0
Santa María|Las Tunas|20.9847|-77.00961|0
Santa María Catorce|Las Tunas|20.99437|-76.67884|0
Santa María Catorce|Las Tunas|20.99478|-76.67306|0
Santa María Cinco|Las Tunas|21.09557|-76.55646|0
Santa María Cuatro|Las Tunas|21.10828|-76.57906|0
Santa María Dieciséis|Las Tunas|20.97861|-76.71006|0
Santa María Diez|Las Tunas|21.02867|-76.6152|0
Santa María Diez y Ocho|Las Tunas|20.95474|-76.72724|0
Santa María Doce|Las Tunas|21.00595|-76.64981|0
Santa María Once|Las Tunas|21.0182|-76.63497|0
Santa María Quince|Las Tunas|20.99468|-76.70122|0
Santa María Seis|Las Tunas|21.07891|-76.57256|0
Santa María Siete|Las Tunas|21.06997|-76.57309|0
Santa María Trece|Las Tunas|21.00852|-76.65622|0
Santa María Tres|Las Tunas|21.12827|-76.58016|0
Santa Rita|Las Tunas|20.83333|-77.66667|0
Santa Rita|Las Tunas|21.12364|-76.53565|0
Santa Rosa|Las Tunas|20.83333|-77.06667|0
Santa Rosa|Las Tunas|21.2231|-77.07203|0
Santa Rosa|Las Tunas|20.84151|-77.66644|0
Santa Rosa|Las Tunas|20.82696|-77.15013|0
Santa Rosalía|Las Tunas|20.73265|-77.45029|0
Santa Teresa|Las Tunas|20.82677|-77.78098|0
Santa Teresa|Las Tunas|21.23948|-76.79103|0
Santa Teresa|Las Tunas|21.16667|-77.08333|0
Santa Teresa|Las Tunas|21.08333|-76.83333|0
Santa Teresa|Las Tunas|21.02709|-76.57122|0
Santiestaban|Las Tunas|21.2|-76.36667|0
Santo Domingo Tres|Las Tunas|21.1179|-76.53428|0
Santo Domingo Uno|Las Tunas|21.15127|-76.53486|0
Santo Tomás|Las Tunas|20.88333|-77.46667|0
Sao Corojo|Las Tunas|20.88211|-77.24437|0
Sao Guásimas|Las Tunas|21.11806|-77.08856|0
Sao Jarrón|Las Tunas|20.85|-77.26667|0
Sao Largo|Las Tunas|20.91667|-77.48333|0
Sao Largo|Las Tunas|20.98721|-76.90183|0
Sao Limpio|Las Tunas|20.93333|-77.26667|0
Sao Malo|Las Tunas|20.98298|-76.61867|0
Sao Mocoso|Las Tunas|21.0|-77.11667|0
Sao Negro|Las Tunas|20.82973|-77.12712|0
Sevilla|Las Tunas|20.81917|-77.5401|0
Silvia|Las Tunas|21.31667|-76.98333|0
Sirven|Las Tunas|20.90236|-77.17732|0
Sirvén|Las Tunas|21.20472|-77.04694|0
Sirvén|Las Tunas|20.90546|-77.1759|0
Sitio González|Las Tunas|20.88333|-77.4|0
Sitio Viejo|Las Tunas|20.74813|-77.59745|0
Sábalo|Las Tunas|20.75086|-77.27698|0
Tabor|Las Tunas|21.35595|-76.94175|0
Tana|Las Tunas|20.81155|-77.44947|0
Tasajera|Las Tunas|21.30535|-77.05244|0
Tesoro|Las Tunas|20.86667|-77.63333|0
Trancó|Las Tunas|20.96691|-77.41005|0
Trinidad|Las Tunas|21.28333|-76.96667|0
Tronconera|Las Tunas|21.12948|-76.47828|0
Tropezón|Las Tunas|21.39859|-77.09562|0
Tuli|Las Tunas|20.8059|-77.68426|0
Vedado|Las Tunas|21.05|-76.5|0
Vedado Cinco|Las Tunas|21.07112|-76.50223|0
Vedado Cuatro|Las Tunas|21.08576|-76.49872|0
Vedado Diez|Las Tunas|21.05842|-76.55374|0
Vedado Nueve|Las Tunas|21.0487|-76.55529|0
Vedado Ocho|Las Tunas|21.05257|-76.5357|0
Vedado Seis|Las Tunas|21.05493|-76.50811|0
Vedado Tres|Las Tunas|21.10717|-76.48995|0
Vega Dos|Las Tunas|21.06748|-76.48815|0
Vega de Mano|Las Tunas|21.13655|-76.38939|0
Veguita Nueva|Las Tunas|21.16508|-76.72936|0
Veinticuatro de Febrero|Las Tunas|21.0615|-76.50382|0
Veintiuno de Septiembre|Las Tunas|21.12889|-76.69676|0
Velazco Diecisiete|Las Tunas|21.16327|-76.55981|0
Velazco Treinta|Las Tunas|21.10828|-76.83207|0
Velazco Treinta y Tres|Las Tunas|21.07891|-76.86053|0
Velazco Treinta y Uno|Las Tunas|21.10192|-76.83832|0
Velazco Veintinueve|Las Tunas|21.11627|-76.8243|0
Velazco Veintiséis|Las Tunas|21.14134|-76.79844|0
Velazco Veintitrés|Las Tunas|21.13754|-76.71358|0
Velazco Veintitrés Adentro|Las Tunas|21.14312|-76.71477|0
Ventorrillo|Las Tunas|21.01179|-76.94773|0
Verdún|Las Tunas|21.07419|-76.48606|0
Versalles|Las Tunas|21.11573|-77.08162|0
Vicente Pérez|Las Tunas|20.79558|-77.69108|0
Viet Nam Heroico|Las Tunas|20.74477|-77.60822|0
Vieta|Las Tunas|21.23333|-76.98333|0
Vieta|Las Tunas|21.1625|-76.34806|0
Villanueva|Las Tunas|21.1267|-77.09503|0
Virama|Las Tunas|20.8|-77.2|0
Virama|Las Tunas|20.84493|-77.17777|0
Vista Alegre|Las Tunas|20.86383|-76.90744|0
Vista Hermosa|Las Tunas|20.9|-77.11667|0
Vista Hermosa|Las Tunas|20.98527|-76.56098|0
Vista Hermosa|Las Tunas|21.22374|-77.02466|0
Vitorte|Las Tunas|21.10684|-76.89514|0
Vázquez|Las Tunas|21.14019|-76.72974|0
Yamagueyes|Las Tunas|20.77667|-77.59594|0
Yamaical|Las Tunas|20.78078|-77.04315|0
Yarey|Las Tunas|21.13215|-76.70498|0
Yariguá Granja|Las Tunas|21.0109|-77.04558|0
Yeso Diez|Las Tunas|20.98477|-76.74373|0
Yeso Dos|Las Tunas|21.12176|-76.73728|0
Yeso Ocho|Las Tunas|21.00644|-76.73975|0
Yeso Siete|Las Tunas|21.02758|-76.73572|0
Yeso Uno|Las Tunas|21.12725|-76.7319|0
Yuraguana|Las Tunas|21.0196|-76.51128|0
Yáquimo|Las Tunas|20.78333|-77.65|0
Zoila|Las Tunas|20.9|-77.26667|0
Zumacara|Las Tunas|20.73194|-77.74417|0
Álvarez|Las Tunas|21.15|-76.91667|0
Ávila|Las Tunas|21.1488|-77.00411|0
Abreu|Matanzas|22.5575|-80.97389|0
Abreu|Matanzas|22.53333|-80.98333|0
Achuris|Matanzas|22.77361|-81.19139|0
Acuario|Matanzas|22.93111|-81.06056|0
Aculadero|Matanzas|22.38333|-80.91667|0
Admiración|Matanzas|22.91667|-80.85|0
Admiración|Matanzas|22.90618|-81.06213|0
Agramonte|Matanzas|22.67739|-81.11577|0
Aguacate|Matanzas|22.87972|-81.08139|0
Aguacate|Matanzas|22.63333|-81.01667|0
Aguas Nuevas|Matanzas|22.82694|-81.16472|0
Aguedita|Matanzas|22.68611|-80.75723|0
Aguedita|Matanzas|22.68697|-80.75396|0
Aguiar|Matanzas|22.65989|-80.7459|0
Aguilar|Matanzas|22.8011|-81.22274|0
Agüica|Matanzas|22.69557|-80.83161|0
Agüica|Matanzas|22.69555|-80.83155|0
Alacranes|Matanzas|22.76723|-81.568|5843
Alambique|Matanzas|22.84017|-81.46645|0
Alameda|Matanzas|22.97757|-80.94077|0
Alcancía|Matanzas|22.83972|-81.55806|0
Alcancía|Matanzas|22.83121|-81.2342|0
Algarrobo|Matanzas|22.46667|-81.15|0
Algorta|Matanzas|22.86612|-81.0261|0
Almagro|Matanzas|22.79167|-81.21139|0
Almantina|Matanzas|22.90043|-80.80287|0
Almanza|Matanzas|23.06667|-81.41667|0
Almendro|Matanzas|22.91917|-81.54167|0
Alonso|Matanzas|22.98333|-80.9|0
Altamisal|Matanzas|22.80816|-80.97638|0
Aluja|Matanzas|22.57278|-80.58508|0
Amador|Matanzas|22.6|-80.76667|0
Amarillas|Matanzas|22.47672|-80.91275|0
Amistad|Matanzas|22.95028|-81.01639|0
Amparo|Matanzas|22.81889|-81.03389|0
Amparo|Matanzas|22.67819|-81.04573|0
América|Matanzas|22.75|-81.0|0
Andorra|Matanzas|22.92572|-80.89517|0
Andrea|Matanzas|22.80694|-81.35147|0
Angelita|Matanzas|22.41667|-80.88333|0
Angostura|Matanzas|22.65|-80.88333|0
Anguila|Matanzas|22.91514|-80.96755|0
Anita|Matanzas|22.36667|-80.95|0
Antigua Saratoga|Matanzas|22.8575|-81.42472|0
Antonia|Matanzas|22.91667|-81.5|0
Antonia|Matanzas|22.87444|-81.0925|0
Antonia|Matanzas|22.87333|-81.06917|0
Antonio Guiteras|Matanzas|22.11667|-81.01667|0
Antonio Hernández|Matanzas|22.8|-81.3|0
Antonio Maceo|Matanzas|22.65322|-80.9956|0
Antón|Matanzas|22.54898|-80.73013|0
Antón|Matanzas|22.54916|-80.73037|0
Apodaca|Matanzas|22.4806|-80.94538|0
Apolo|Matanzas|22.93667|-81.64167|0
Arango|Matanzas|22.68104|-80.73931|0
Arango|Matanzas|22.41667|-80.93333|0
Aranjuez|Matanzas|22.45|-80.93333|0
Arco Iris|Matanzas|22.79732|-81.38762|0
Armas|Matanzas|22.63333|-80.78333|0
Armas|Matanzas|22.56333|-80.86056|0
Armonía|Matanzas|22.7841|-81.04821|0
Armonía|Matanzas|22.73754|-81.4716|0
Arratia|Matanzas|22.74468|-81.31445|0
Arrieta|Matanzas|22.91667|-81.31667|0
Arrieta|Matanzas|22.76667|-80.9|0
Arroyo|Matanzas|22.8394|-81.02777|0
Arroyo|Matanzas|22.83871|-81.02826|0
Artemisa|Matanzas|22.63144|-80.59269|0
Artemisa|Matanzas|22.63111|-80.59361|0
Asiento de Maya|Matanzas|23.01383|-81.40154|0
Ategorrieta|Matanzas|22.9386|-80.95139|0
Atrevido|Matanzas|22.83333|-81.28333|0
Atrevido|Matanzas|22.78333|-81.48333|0
Audaz|Matanzas|22.89946|-81.29447|0
Aurora|Matanzas|23.0471|-80.77596|0
Aurora|Matanzas|23.05667|-80.77722|0
Aurora|Matanzas|22.8075|-81.215|0
Australia|Matanzas|22.49939|-81.1359|5250
Babiney|Matanzas|22.83126|-81.58647|0
Babiney|Matanzas|22.83|-81.58389|0
Babujales|Matanzas|22.47315|-81.05891|0
Bacallao|Matanzas|22.76667|-80.71667|0
Bacallao|Matanzas|22.70333|-80.95889|0
Bachicha|Matanzas|23.11667|-81.28333|0
Bacunayagua|Matanzas|23.14306|-81.675|0
Balnearios Menéndez|Matanzas|23.04083|-80.80056|0
Banagüises|Matanzas|22.77614|-80.84843|0
Bascales|Matanzas|22.65963|-80.99824|0
Batalla|Matanzas|22.8|-80.76667|0
Batey Nuevo|Matanzas|22.83333|-80.91667|0
Batey Viejo|Matanzas|22.40096|-81.45397|0
Bella Unión|Matanzas|22.73|-80.68861|0
Bellamar|Matanzas|22.83534|-80.86374|0
Bellavista|Matanzas|23.01222|-81.60278|0
Benavides|Matanzas|22.9866|-81.6767|0
Bermeja|Matanzas|22.80572|-81.62592|0
Bermeja|Matanzas|22.14|-80.95974|0
Bermejas|Matanzas|22.14045|-80.93753|20
Biajacas|Matanzas|22.49384|-81.00392|0
Boca de Camarioca|Matanzas|23.11014|-81.36532|0
Bolaños|Matanzas|23.05513|-80.77727|0
Bolondrón|Matanzas|22.76307|-81.4478|6778
Bomba|Matanzas|22.63333|-80.76667|0
Botino|Matanzas|22.98923|-81.31675|0
Botino|Matanzas|22.99025|-81.3228|0
Brito|Matanzas|22.76667|-80.58333|0
Brufau|Matanzas|22.77616|-80.65495|0
Bruffao|Matanzas|22.8901|-81.23753|0
Buen Retiro|Matanzas|22.95481|-81.7058|0
Buena Ventura|Matanzas|22.69833|-81.03528|0
Buena Ventura|Matanzas|22.27667|-81.21917|0
Buena Vista|Matanzas|23.01084|-81.60542|0
Buena Vista|Matanzas|23.06232|-81.33484|0
Buena Vista|Matanzas|22.6354|-81.46989|0
Buenaventura|Matanzas|22.83333|-81.43333|0
Buenavista|Matanzas|22.96452|-81.2526|0
Cabecera|Matanzas|22.72476|-80.69666|0
Cabezas|Matanzas|22.84153|-81.67834|0
Cafetal|Matanzas|22.76278|-81.17778|0
Caimital|Matanzas|22.42964|-80.92979|0
Caimital de Ortega|Matanzas|22.63333|-80.83333|0
Caimito|Matanzas|22.43333|-80.93333|0
Caimito del Hanábana|Matanzas|22.43333|-80.91667|0
Caletón|Matanzas|22.28949|-81.20534|0
Calimete|Matanzas|22.5342|-80.91105|23255
Calzadilla|Matanzas|22.67861|-80.70278|0
Calzadilla|Matanzas|22.67083|-80.70444|0
Camarioca|Matanzas|23.06157|-81.35557|0
Camilo Cienfuegos|Matanzas|22.67878|-80.55369|0
Camilo Cienfuegos|Matanzas|22.55826|-80.74697|0
Camilo Cienfuegos|Matanzas|22.52655|-81.16892|0
Camilo Cienfuegos Dos|Matanzas|22.67551|-81.28175|100
Camilo Cienfuegos Uno|Matanzas|22.69535|-81.27775|100
Campo Alegre|Matanzas|22.58339|-80.59119|0
Campo Florido|Matanzas|22.81222|-81.00167|8269
Canaleta|Matanzas|22.77335|-81.04489|0
Canasí|Matanzas|22.48333|-80.88333|0
Caney|Matanzas|22.63333|-80.95|0
Caney Uno|Matanzas|22.61913|-80.95743|0
Cantel|Matanzas|23.05463|-81.32255|0
Cao bas|Matanzas|22.88333|-81.43333|0
Caobas|Matanzas|22.93698|-81.44773|0
Caobas Viejas|Matanzas|22.46667|-80.86667|0
Capitolio|Matanzas|22.94933|-81.02832|0
Capitolio Nuevo|Matanzas|22.94031|-81.05001|0
Capitolio Viejo|Matanzas|22.94936|-81.02818|0
Capote|Matanzas|22.93972|-81.23556|0
Carbonera|Matanzas|23.08483|-81.44414|0
Carbonera|Matanzas|22.80768|-80.9324|0
Carcel|Matanzas|22.73333|-80.9|0
Carlos Rodríguez|Matanzas|22.89668|-80.88056|0
Carlos Rojas|Matanzas|22.86418|-81.18858|0
Carmen|Matanzas|22.81444|-81.15528|0
Carmen Crespo|Matanzas|22.81694|-81.56333|0
Carmen Hernández|Matanzas|22.86954|-81.60835|0
Carolina|Matanzas|22.9|-81.28333|0
Carolina|Matanzas|22.87398|-81.06941|0
Carreras|Matanzas|22.61667|-81.43333|0
Cascorro|Matanzas|22.44508|-80.98331|0
Castañeda|Matanzas|22.55|-80.9|0
Casualidad|Matanzas|23.04444|-80.815|0
Casualidad|Matanzas|23.04111|-80.82722|0
Cayo Espino|Matanzas|22.35|-80.96667|0
Cayo Hueso|Matanzas|22.8|-80.76667|0
Cayo Palmar|Matanzas|22.6|-80.83333|0
Cayo Palmar|Matanzas|22.48333|-80.73333|0
Cayo Piedra|Matanzas|22.97389|-81.06667|0
Cayo Ramona|Matanzas|22.14001|-81.01967|0
Caña de Castilla|Matanzas|23.03111|-80.75833|0
Cedro Alto|Matanzas|23.05624|-81.66366|0
Ceiba Alta Cuabalitos|Matanzas|22.88355|-81.28574|0
Ceiba Mocha|Matanzas|22.98039|-81.72253|0
Ceiba del Agua|Matanzas|23.07324|-81.31229|0
Cejas San Jorge|Matanzas|22.76667|-81.36667|0
Celorio|Matanzas|22.5|-80.91667|0
Censo|Matanzas|22.65|-80.86667|0
Cepero|Matanzas|22.45|-80.98333|0
Ceres|Matanzas|22.88722|-81.19889|0
Cervantes|Matanzas|23.06481|-81.30508|0
Chacón|Matanzas|22.88042|-81.40217|0
Chicago|Matanzas|22.95291|-80.81975|0
China|Matanzas|22.96139|-81.66778|0
Chirino|Matanzas|23.05761|-81.60761|0
Cidra|Matanzas|22.92175|-81.54141|0
Cimo|Matanzas|22.38133|-80.98723|0
Cinturón Diez|Matanzas|22.6753|-80.66787|0
Cinturón Dos|Matanzas|22.69936|-80.65212|0
Cinturón Uno|Matanzas|22.70425|-80.64036|0
Ciro Redondo|Matanzas|22.72305|-81.18724|0
Ciruela|Matanzas|22.65061|-80.72762|0
Ciénaga de Pedregal|Matanzas|22.15|-80.81667|0
Ciénaga del Caimital|Matanzas|23.00389|-80.88722|0
Clementina|Matanzas|22.75167|-81.15944|0
Cocodrilo|Matanzas|22.09593|-80.74694|0
Cocodrilos|Matanzas|22.63778|-81.55972|0
Coliseo|Matanzas|22.90991|-81.30448|0
Colmena|Matanzas|22.9725|-81.30417|0
Colonia Arrieta|Matanzas|22.79917|-81.1425|0
Colorada|Matanzas|22.99778|-81.63306|0
Coloso|Matanzas|22.88498|-81.03305|0
Colón|Matanzas|22.72108|-80.90368|63882
Concepción|Matanzas|22.9037|-80.98824|0
Concepción|Matanzas|22.88667|-81.55194|0
Concepción|Matanzas|22.70667|-81.57444|0
Concepción|Matanzas|22.78733|-80.81389|0
Conchita|Matanzas|22.74194|-80.86056|0
Conchita|Matanzas|22.78139|-81.26306|0
Conconí|Matanzas|23.04194|-80.80111|0
Condesa|Matanzas|22.90652|-81.48294|0
Consuelo|Matanzas|22.94833|-81.43389|0
Conteo|Matanzas|22.885|-81.24333|0
Contreras|Matanzas|22.94166|-81.16468|0
Conuco del Monte|Matanzas|22.61667|-81.0|0
Corojito|Matanzas|22.45082|-80.9515|0
Corojo|Matanzas|22.45|-80.95|0
Coronado|Matanzas|22.9389|-81.37624|0
Coronel|Matanzas|22.74778|-81.21472|0
Corral Nuevo|Matanzas|23.05914|-81.67488|0
Coto|Matanzas|22.66667|-81.28333|0
Covadonga|Matanzas|22.81667|-80.7|0
Covadonga|Matanzas|22.79434|-80.68831|0
Crimea|Matanzas|22.55562|-81.17866|0
Cruz|Matanzas|22.8|-80.71667|0
Cruz|Matanzas|22.66083|-80.75806|0
Cuabalejo|Matanzas|22.88333|-81.26667|0
Cuabalito|Matanzas|22.88355|-81.28574|0
Cuartel|Matanzas|22.63333|-81.31667|0
Cuatro Caminos|Matanzas|22.5541|-80.90373|0
Cuatro Caminos|Matanzas|23.06696|-81.27957|0
Cuatro Caminos|Matanzas|22.8007|-81.06868|0
Cuatro Esquinas|Matanzas|22.7208|-80.67246|0
Cuatro Hermanos|Matanzas|22.58333|-80.83333|0
Cuba Libre|Matanzas|22.83416|-81.1392|0
Cuba Libre|Matanzas|22.73411|-81.30454|0
Cubillas|Matanzas|22.75|-80.61667|0
Cunagua|Matanzas|22.76667|-80.75|0
Curamagüey|Matanzas|22.63418|-80.91406|0
Curamagüey|Matanzas|22.99895|-80.80393|0
Curva de Sabana Grande|Matanzas|22.63131|-81.50204|0
Cuzco Valladares|Matanzas|22.72227|-81.58796|0
Cárdenas|Matanzas|23.03632|-81.20602|98515
Céspedes|Matanzas|22.54667|-80.85139|0
Deleite|Matanzas|22.96583|-81.27722|0
Deleite|Matanzas|22.98869|-80.77262|0
Delicias|Matanzas|22.86667|-81.48333|0
Delicias|Matanzas|22.76694|-81.24472|0
Delicias|Matanzas|22.58333|-80.86667|0
Delirio|Matanzas|22.85983|-81.09427|0
Demetrio|Matanzas|22.56667|-80.78333|0
Demetrio|Matanzas|22.5276|-80.82442|0
Descanso|Matanzas|22.77083|-81.17833|0
Deseada|Matanzas|22.73978|-80.93362|0
Deseada|Matanzas|22.73028|-81.03389|0
Desempeño|Matanzas|22.96861|-81.16167|0
Desengaño|Matanzas|22.80667|-81.05583|0
Desengaño|Matanzas|22.70366|-80.88568|0
Desengaño|Matanzas|22.70356|-80.88538|0
Deseo|Matanzas|22.6|-80.88333|0
Desquite|Matanzas|22.66972|-80.76167|0
Desquite|Matanzas|22.64848|-80.77523|0
Destino|Matanzas|22.78333|-81.46667|0
Diana|Matanzas|22.80345|-81.32382|0
Dichosa|Matanzas|22.88333|-81.33333|0
Dolores|Matanzas|23.06667|-81.31667|0
Dolores|Matanzas|22.91667|-80.83333|0
Dolores|Matanzas|22.78808|-81.3405|0
Dolores|Matanzas|22.61667|-80.9|0
Dolores Junco|Matanzas|22.98527|-81.33622|0
Dolorita|Matanzas|22.75972|-81.15167|0
Dolorita|Matanzas|22.9|-80.95|0
Dominica|Matanzas|22.48333|-80.9|0
Dos Hermanas|Matanzas|22.60832|-80.98254|0
Dos Hermanos|Matanzas|22.68703|-81.22185|0
Dos Hermanos|Matanzas|22.62112|-81.00686|0
Dos Ríos|Matanzas|22.50863|-80.79646|0
Dueñas|Matanzas|22.51667|-81.08333|0
Dulce Nombre|Matanzas|22.74059|-80.65997|0
Dupont|Matanzas|23.17306|-81.21583|0
Echevarría|Matanzas|22.45|-80.71667|0
Echeverría|Matanzas|22.78548|-80.89626|0
Eden Park|Matanzas|22.73333|-81.35|0
El Abra de Yumurí|Matanzas|23.05556|-81.58639|0
El Algarrobo|Matanzas|22.63015|-81.04624|0
El Banco|Matanzas|22.63333|-80.86667|0
El Berro|Matanzas|22.71667|-81.08806|0
El Borro|Matanzas|22.91667|-80.88333|0
El Cafetal|Matanzas|22.9286|-81.413|0
El Caimito|Matanzas|22.715|-81.58833|0
El Canet|Matanzas|22.99409|-81.50541|0
El Cangrejo|Matanzas|23.02292|-81.59239|0
El Carmelo|Matanzas|22.43965|-81.14426|20
El Carmen|Matanzas|22.83667|-81.05806|0
El Carmen|Matanzas|22.76472|-81.01917|0
El Carmen|Matanzas|22.88333|-81.0|0
El Carmen|Matanzas|22.76667|-80.78333|0
El Carmen|Matanzas|22.9471|-81.67267|0
El Carmen|Matanzas|22.86976|-81.60798|0
El Castillito|Matanzas|23.00816|-81.17436|0
El Chino|Matanzas|22.67823|-80.77685|0
El Ciego|Matanzas|22.75839|-81.27219|0
El Ciervo|Matanzas|22.63333|-81.4|0
El Cocal|Matanzas|22.68611|-81.04556|0
El Coloso|Matanzas|22.88482|-81.03272|0
El Corojo|Matanzas|22.79252|-81.52421|0
El Cristo|Matanzas|22.98083|-80.65876|0
El Cuba|Matanzas|22.67287|-80.83261|0
El Descanso|Matanzas|22.93417|-81.29778|0
El Desquite|Matanzas|22.57673|-80.91535|0
El Diamante|Matanzas|22.97669|-81.35624|0
El Dichoso|Matanzas|22.73616|-81.40172|0
El Elevado|Matanzas|22.74954|-80.95908|0
El Escorial|Matanzas|22.8|-81.11667|0
El Estante|Matanzas|22.69877|-81.56505|0
El Feliz|Matanzas|22.75528|-81.49389|0
El Francisco|Matanzas|22.97145|-81.39863|0
El Francisco|Matanzas|22.97155|-81.39848|0
El Galeón|Matanzas|22.68516|-81.53361|0
El Guayabo|Matanzas|22.83167|-81.06722|0
El Lechuza|Matanzas|22.80583|-81.04583|0
El Letrero|Matanzas|22.45676|-81.07331|0
El Limón|Matanzas|22.75|-80.55|0
El Mamey|Matanzas|22.69177|-81.11135|0
El Mamey|Matanzas|22.7767|-81.18659|0
El Martillo|Matanzas|22.91583|-80.96817|0
El Modelo|Matanzas|22.62818|-81.07068|0
El Mogote|Matanzas|22.9215|-81.67265|0
El Naranjo|Matanzas|22.70306|-81.58222|0
El Novillo|Matanzas|22.48333|-80.58333|0
El Palmar|Matanzas|22.73667|-81.05806|0
El Pan|Matanzas|23.01944|-81.70694|0
El Peaje|Matanzas|22.12367|-81.00679|0
El Peñón|Matanzas|22.88333|-80.91667|0
El Peñón|Matanzas|22.88939|-80.9216|0
El Pilar|Matanzas|23.09903|-81.36412|0
El Pino|Matanzas|22.78414|-81.03175|0
El Polvorín|Matanzas|22.0669|-81.02101|0
El Puente|Matanzas|22.84375|-81.19149|0
El Puntal|Matanzas|22.81667|-80.98333|0
El Quemado|Matanzas|22.95|-81.18333|0
El Rancho|Matanzas|23.01372|-81.66175|0
El Recurso|Matanzas|22.66667|-80.9|0
El Retiro|Matanzas|23.08528|-81.57639|0
El Retiro|Matanzas|22.97692|-81.49611|0
El Rincón|Matanzas|22.12321|-80.90061|0
El Rocío|Matanzas|22.61415|-80.96992|0
El Roque|Matanzas|22.88194|-81.52333|0
El Roque|Matanzas|22.76545|-81.05736|0
El Rosario|Matanzas|23.08187|-81.61617|0
El Rosario|Matanzas|22.72528|-81.03861|0
El Rosario|Matanzas|22.993|-81.71151|0
El Salvial|Matanzas|22.35|-80.95|0
El Sordo|Matanzas|22.89503|-80.86078|0
El Sordo|Matanzas|22.89519|-80.86126|0
El Tejar|Matanzas|22.83024|-80.84782|0
El Tiempo|Matanzas|22.80455|-81.6386|0
El Toro|Matanzas|22.87044|-81.26872|0
El Toro|Matanzas|22.87222|-81.2425|0
El Tumbadero|Matanzas|22.99222|-81.46722|0
El Tíviri|Matanzas|22.92193|-81.09026|0
El Vínculo|Matanzas|22.38622|-81.49827|0
El Zarzal|Matanzas|22.85|-80.83333|0
El Ángel|Matanzas|22.48333|-80.95|0
El Árbol de Guernica|Matanzas|23.04|-80.61694|0
Elizalde|Matanzas|22.7185|-81.2224|0
Elizarde|Matanzas|22.72567|-81.19629|0
Empresa|Matanzas|22.68333|-81.33333|0
Encarnación|Matanzas|22.71667|-80.67167|0
Enma Luisa|Matanzas|22.83655|-80.91152|0
Ernestina|Matanzas|22.60583|-80.74583|0
Escambray|Matanzas|22.40799|-80.9945|0
España Republicana|Matanzas|22.80569|-81.02229|0
Esperanza|Matanzas|22.56723|-80.70125|0
Esperanza|Matanzas|22.73333|-81.48333|0
Esperanza|Matanzas|22.69|-81.10944|0
Esquina de Ponce|Matanzas|22.95167|-81.26972|0
Esquina de Tejas|Matanzas|22.95629|-81.22598|0
Esteban Hernández|Matanzas|22.95198|-80.93755|0
Estrada|Matanzas|22.8|-81.28333|0
Fabián|Matanzas|22.6958|-81.5785|0
Favorito|Matanzas|22.94676|-80.87627|0
Fe del Valle|Matanzas|22.71457|-80.63436|0
Felicidad|Matanzas|22.85056|-81.08972|0
Fernández|Matanzas|22.46667|-80.88333|0
Figueras|Matanzas|23.13556|-81.68944|0
Figueredo|Matanzas|22.93333|-80.98333|0
Finca Limonar|Matanzas|22.78257|-81.04227|0
Flor de Cuba|Matanzas|22.74928|-80.93387|0
Flores|Matanzas|22.86833|-81.17639|0
Frank País|Matanzas|22.79147|-80.8019|0
Fraternidad|Matanzas|22.72361|-81.02556|0
Fructuoso Rodríguez|Matanzas|22.89|-81.41663|0
Fábrica de Hielo|Matanzas|22.48642|-81.1396|0
Fácil|Matanzas|22.5825|-80.86222|0
García|Matanzas|22.88333|-81.46667|0
García|Matanzas|22.82833|-81.12306|0
García Capote|Matanzas|22.74803|-80.96589|0
Garmendía|Matanzas|22.68694|-80.845|0
Giraldo Díaz|Matanzas|22.83083|-80.88295|0
Girones|Matanzas|22.62476|-80.83576|0
Gispert|Matanzas|22.6793|-80.93819|0
Gispert|Matanzas|22.6793|-80.93815|0
Godínez|Matanzas|22.52788|-80.88598|0
Gonzalo|Matanzas|22.8|-81.41667|0
Gori|Matanzas|22.72667|-80.77361|0
Gran Batalla|Matanzas|22.69561|-81.08625|0
Gran Vía|Matanzas|22.93333|-80.75|0
Granma|Matanzas|22.91367|-81.27805|0
Gratitud|Matanzas|22.80174|-81.14156|0
Guacamaya|Matanzas|22.46667|-80.78333|0
Guachinango|Matanzas|22.76667|-80.66667|0
Guamajales|Matanzas|22.62569|-81.05425|0
Guamuta|Matanzas|22.85343|-80.91495|0
Guamuticas|Matanzas|22.8|-80.96667|0
Guamuticas|Matanzas|22.78333|-80.96667|0
Guanábana|Matanzas|22.98221|-81.51105|0
Guareiras|Matanzas|22.65054|-80.92798|0
Guareiras|Matanzas|22.65|-80.95|0
Guasasa|Matanzas|22.05629|-80.79038|0
Guasasa|Matanzas|22.05632|-80.79047|0
Guasimal|Matanzas|22.80386|-80.77924|0
Guasimal|Matanzas|22.63333|-81.53333|0
Guasimal|Matanzas|22.51667|-80.83333|0
Guasimal|Matanzas|22.80377|-80.77926|0
Guasimal del Toro|Matanzas|22.86175|-81.26104|0
Guayabo|Matanzas|22.72556|-80.87222|0
Guayabo Blanco|Matanzas|22.3|-80.91667|0
Guerra|Matanzas|22.76602|-81.5445|0
Guerrero|Matanzas|22.8808|-81.32286|0
Guerrero|Matanzas|22.77022|-80.72913|0
Guásimas|Matanzas|23.09834|-81.28222|0
Güira de Macurijes|Matanzas|22.74075|-81.39396|0
Habana|Matanzas|22.79036|-80.83373|0
Habana|Matanzas|22.82224|-80.83593|0
Hatillo|Matanzas|22.84273|-81.33049|0
Hato de Jicarita|Matanzas|22.63509|-81.46995|0
Hato de Jicarita|Matanzas|22.62328|-81.46581|0
Hatuey|Matanzas|22.80789|-80.72915|0
Hatuey|Matanzas|22.96923|-80.88516|0
Helechal|Matanzas|22.13361|-80.99913|0
Henequenero|Matanzas|23.03028|-81.22139|0
Heredera de Muro|Matanzas|22.55|-80.96667|0
Herederos de Baltasar Gómez|Matanzas|22.81667|-81.26667|0
Hermanos Ruiz|Matanzas|22.48333|-80.91667|0
Herrera|Matanzas|22.87167|-81.14306|0
Hondones|Matanzas|22.21728|-81.12209|0
Hondón|Matanzas|22.59303|-80.88978|0
Horacio Rodríguez|Matanzas|22.98575|-81.36417|0
Hoyada|Matanzas|22.49871|-80.90467|0
Hoyo Colorado|Matanzas|22.97737|-80.7794|0
Hoyo Guayabo|Matanzas|22.55|-80.83333|0
Hoyo del Guayabal|Matanzas|22.6|-80.96667|0
Humberto Álvarez|Matanzas|23.09705|-81.30182|0
Ibarra|Matanzas|22.96567|-81.49161|0
Ibarra|Matanzas|22.96389|-81.51694|0
Ibarra|Matanzas|22.78854|-81.55497|0
Iliana|Matanzas|22.68417|-80.55694|0
Indarra|Matanzas|22.54937|-80.92288|0
Indio Hatuey|Matanzas|22.81903|-81.01263|0
Isidora|Matanzas|22.41667|-80.9|0
Israel Ruiz|Matanzas|22.78771|-80.61967|0
Itabo|Matanzas|22.94878|-80.85277|0
Itabo|Matanzas|22.94908|-80.85272|0
Izquierdo|Matanzas|22.98031|-81.37928|0
Jacán|Matanzas|22.65795|-80.79235|0
Jacán|Matanzas|22.85023|-81.37082|0
Jagüey Grande|Matanzas|22.52629|-81.12855|54363
Jaime López|Matanzas|22.80284|-81.29639|0
Jesucito|Matanzas|22.81583|-81.085|0
Jesús María|Matanzas|22.93353|-81.61356|0
Jesús Rabí|Matanzas|22.53001|-80.86675|0
Jibacoa|Matanzas|22.85|-80.85|0
Jicarita|Matanzas|22.59167|-80.84389|0
Jicarita|Matanzas|22.77263|-81.46164|0
Jigüe|Matanzas|22.78959|-80.80661|0
Jiménez|Matanzas|22.63333|-81.23333|0
Josué País|Matanzas|22.3|-81.23333|0
José Martí|Matanzas|22.79373|-80.62531|0
José María Duarte|Matanzas|22.77671|-80.61818|0
José Smith Comas|Matanzas|22.98076|-81.17058|0
Jovellanos|Matanzas|22.80454|-81.19177|47164
Juan García|Matanzas|22.81667|-81.43333|0
Juan Gualberto Gómez|Matanzas|22.86217|-81.54915|0
Juan Ávila|Matanzas|22.83809|-81.49739|0
Juanita|Matanzas|22.91667|-81.5|0
Juanita|Matanzas|22.68528|-81.53417|0
Jucanesa|Matanzas|22.66667|-80.75|0
Julia|Matanzas|22.83333|-81.41667|0
Julio Reyes Cairo|Matanzas|22.81662|-81.13562|0
Julián Alemán|Matanzas|23.12086|-81.34713|0
Junco|Matanzas|22.78868|-81.19336|0
Kawama|Matanzas|23.13333|-81.3|0
Kindelán|Matanzas|22.9774|-80.73754|0
La Amalia|Matanzas|22.84306|-81.10028|0
La América|Matanzas|22.6|-81.23333|0
La Angelita|Matanzas|22.51667|-80.83333|0
La Angelita|Matanzas|22.55651|-80.76838|0
La Antonia|Matanzas|22.93083|-81.48435|0
La Arboleda|Matanzas|22.82083|-81.08889|0
La Barca|Matanzas|22.86667|-81.3|0
La Benita|Matanzas|22.79139|-81.58639|0
La Bomba|Matanzas|22.80587|-81.28835|0
La Cachurra|Matanzas|23.09127|-81.26633|0
La Calera|Matanzas|23.02056|-81.21639|0
La Campana|Matanzas|22.98561|-81.63777|0
La Caoba|Matanzas|22.48333|-81.13333|0
La Caridad|Matanzas|22.86667|-81.45|0
La Caridad|Matanzas|22.8|-81.43333|0
La Caridad|Matanzas|22.66667|-81.51667|0
La Caridad|Matanzas|22.65|-81.36667|0
La Caridad|Matanzas|22.70228|-80.95777|0
La Caridad|Matanzas|22.52118|-81.06197|0
La Caridad de Rueda|Matanzas|22.79443|-81.14468|0
La Carlota|Matanzas|22.74383|-81.19459|0
La Caseta|Matanzas|22.93343|-81.55476|0
La Cañada|Matanzas|22.53333|-80.83333|0
La Ceiba|Matanzas|22.13999|-80.91345|0
La Ceiba|Matanzas|22.9225|-81.4325|0
La Ceiba|Matanzas|22.60304|-81.26201|0
La Chucha|Matanzas|22.85333|-81.10472|0
La Chucha|Matanzas|22.75241|-81.00755|0
La Chucha|Matanzas|22.46023|-80.93277|0
La Ciega|Matanzas|22.81667|-80.76667|0
La Cocina|Matanzas|23.11667|-81.36667|0
La Colmena|Matanzas|22.54099|-80.68204|0
La Comesón|Matanzas|22.45|-80.96667|0
La Conchita|Matanzas|23.06421|-81.57386|0
La Conga|Matanzas|22.94987|-81.45551|0
La Cuchilla|Matanzas|22.65625|-80.67292|0
La Cuchilla|Matanzas|22.68254|-80.93043|0
La Cumbre|Matanzas|23.1|-81.58333|0
La Curva|Matanzas|22.45|-80.91667|0
La Defensa|Matanzas|22.9523|-81.44983|0
La Delicia|Matanzas|23.02405|-81.43636|0
La Dolores|Matanzas|22.46667|-80.95|0
La Elvira|Matanzas|22.88333|-80.85|0
La Emilia|Matanzas|23.11533|-81.30525|0
La Empresa|Matanzas|22.92278|-81.59639|0
La Encrucijada|Matanzas|22.99868|-81.58172|0
La Enriqueta|Matanzas|22.85324|-81.0216|0
La Esperanza|Matanzas|23.05|-81.38333|0
La Esperanza|Matanzas|22.7462|-81.51826|0
La Esperanza|Matanzas|22.67889|-80.56667|0
La Esperanza|Matanzas|22.66299|-81.55665|0
La Esperanza|Matanzas|22.57498|-80.92181|0
La Esperanza|Matanzas|23.03559|-80.74636|0
La Esperanza|Matanzas|23.0068|-81.24216|0
La Esperanza|Matanzas|22.83391|-81.13017|0
La Esperanza|Matanzas|22.82572|-80.99578|0
La Esperanza|Matanzas|22.78707|-80.73776|0
La Esperanza|Matanzas|22.74629|-81.5185|0
La Esperanza|Matanzas|22.5652|-80.92923|0
La Esperanza|Matanzas|23.03501|-80.73694|0
La Esperanza|Matanzas|22.67192|-80.80598|0
La Estrella|Matanzas|23.06667|-81.3|0
La Estrella|Matanzas|23.04306|-81.59472|0
La Estrella|Matanzas|22.58333|-80.93333|0
La Estrella|Matanzas|22.96832|-81.23885|0
La Estrella|Matanzas|22.79309|-81.29035|0
La Eugenia|Matanzas|22.88444|-81.095|0
La Faja|Matanzas|22.5728|-80.86188|0
La Fermina|Matanzas|22.80066|-81.11327|0
La Flora|Matanzas|22.91474|-81.07702|0
La Flora|Matanzas|22.49689|-80.91039|0
La Forestal|Matanzas|22.07254|-80.74378|0
La Fortunita|Matanzas|22.79604|-81.15316|0
La Fruta|Matanzas|22.7275|-80.69278|0
La Gabriela|Matanzas|22.82694|-81.39604|0
La Gabriela|Matanzas|22.82639|-81.39639|0
La Ganadera|Matanzas|23.07826|-81.55473|0
La Gloria|Matanzas|23.06556|-81.61889|0
La Gloria|Matanzas|22.48333|-80.81667|0
La Graciosa|Matanzas|22.78583|-81.01361|0
La Granja|Matanzas|23.01667|-81.16667|0
La Granja|Matanzas|22.89167|-81.14972|0
La Guajira|Matanzas|22.7988|-81.15926|0
La Guinea|Matanzas|22.55844|-80.70004|0
La Inés|Matanzas|22.59643|-80.82823|0
La Isabel|Matanzas|22.70382|-81.20566|0
La Isabel|Matanzas|22.51755|-80.95309|0
La Isabel|Matanzas|22.98024|-81.06384|0
La Jagua|Matanzas|22.90234|-80.73529|0
La Josefa|Matanzas|22.9|-81.38333|0
La Josefa|Matanzas|22.78641|-81.47705|0
La Juanita|Matanzas|23.05|-81.63333|0
La Juanita|Matanzas|22.94139|-81.50806|0
La Juanita|Matanzas|22.87694|-81.10806|0
La Juanita|Matanzas|22.78333|-81.38333|0
La Juanita|Matanzas|22.69417|-81.09111|0
La Juanita|Matanzas|22.8049|-80.95611|0
La Juanita|Matanzas|23.09558|-81.40561|0
La Juanita|Matanzas|22.4625|-81.03951|0
La Juanita|Matanzas|22.88589|-80.98238|0
La Juanita|Matanzas|22.55616|-80.76287|0
La Julia|Matanzas|22.83333|-81.41667|0
La Julia|Matanzas|22.98028|-81.36371|0
La Jutía|Matanzas|22.489|-80.85148|0
La Jócuma|Matanzas|22.57147|-81.15956|0
La Laguna|Matanzas|22.96667|-80.93333|0
La Lanza|Matanzas|22.66936|-81.59422|0
La Lima|Matanzas|22.86667|-80.98333|0
La Lisa|Matanzas|22.66667|-80.76667|0
La Loma|Matanzas|22.61436|-80.87875|0
La Lonja|Matanzas|22.79417|-81.0275|0
La Lucía|Matanzas|22.69361|-81.04722|0
La Luisa|Matanzas|22.92056|-81.47861|0
La Luisa|Matanzas|22.74444|-80.92556|0
La Luisa|Matanzas|22.64142|-81.27727|0
La Luisa|Matanzas|23.10506|-81.30564|0
La Luisa|Matanzas|22.98522|-81.51945|0
La Luisa|Matanzas|22.747|-80.89034|0
La Luz|Matanzas|22.97056|-81.60306|0
La Majagua|Matanzas|22.5|-80.66667|0
La Marina|Matanzas|23.01692|-81.48549|0
La María|Matanzas|22.72028|-80.99722|0
La María|Matanzas|22.53333|-81.11667|0
La Matilde|Matanzas|22.69278|-81.15694|0
La Matilde|Matanzas|22.46667|-80.7|0
La Matilde|Matanzas|22.55825|-81.17909|0
La Merced|Matanzas|22.94028|-81.28417|0
La Niña|Matanzas|23.06139|-81.60944|0
La Norberta|Matanzas|22.78333|-80.91667|0
La Palma|Matanzas|22.89046|-81.49086|0
La Palma|Matanzas|22.73|-80.70306|0
La Palma|Matanzas|22.86867|-81.48283|0
La Palma de Mendiola|Matanzas|22.86667|-81.5|0
La Paloma|Matanzas|22.94528|-81.67611|0
La Paloma|Matanzas|22.48333|-80.95|0
La Paloma|Matanzas|22.70378|-80.61878|0
La Panchita|Matanzas|22.75|-80.68333|0
La Panchita|Matanzas|22.67668|-80.92185|0
La Pargo|Matanzas|22.90861|-81.56583|0
La Pargo|Matanzas|22.9|-81.56667|0
La Paula|Matanzas|22.8225|-81.11972|0
La Paz|Matanzas|22.72639|-80.96833|0
La Paz|Matanzas|22.51667|-80.9|0
La Paz|Matanzas|22.73333|-80.98333|0
La Perla|Matanzas|22.94444|-81.59694|0
La Perla|Matanzas|22.49714|-81.15961|0
La Perla|Matanzas|22.49863|-81.16229|0
La Perla|Matanzas|22.64594|-81.05244|0
La Peña|Matanzas|22.58909|-80.77686|0
La Picadora|Matanzas|22.90611|-81.41306|0
La Picadora|Matanzas|22.50666|-81.10748|0
La Planta|Matanzas|22.9181|-80.8719|0
La Plata|Matanzas|22.46128|-81.01678|0
La Pollera|Matanzas|22.67907|-80.6004|0
La Prueba|Matanzas|22.73604|-81.34444|0
La Quincena-Cortadilla|Matanzas|23.00824|-81.61332|0
La Quinta|Matanzas|22.97222|-81.07944|0
La Quinta|Matanzas|22.94889|-81.06722|0
La Recría|Matanzas|22.68066|-80.62701|0
La Recría|Matanzas|22.94614|-81.0406|0
La Reparación|Matanzas|22.68577|-81.58432|0
La Reunión|Matanzas|23.00493|-81.51233|0
La Rosa|Matanzas|22.66083|-80.91988|0
La Rosa|Matanzas|22.55|-81.11667|0
La Rosa|Matanzas|22.51667|-80.93333|0
La Rosita|Matanzas|22.75575|-81.17704|0
La Rosita|Matanzas|22.56667|-81.1|0
La Rosita|Matanzas|22.85468|-81.09177|0
La Rosita|Matanzas|22.66921|-80.92567|0
La Sabana|Matanzas|22.65|-81.03333|0
La Sierra|Matanzas|22.4|-80.91667|0
La Sierrita|Matanzas|22.98031|-81.29839|0
La Sonora|Matanzas|22.99523|-81.21375|0
La Teja|Matanzas|23.07675|-80.78737|0
La Teresa|Matanzas|22.94727|-81.20711|0
La Vega|Matanzas|22.60824|-80.9213|0
La Vega|Matanzas|22.60822|-80.92116|0
La Velata|Matanzas|22.765|-81.48222|0
La Victoria|Matanzas|22.93058|-81.40832|0
La Viuda|Matanzas|22.76667|-81.28333|0
La Yaya|Matanzas|22.51881|-80.77944|0
La Yuca|Matanzas|22.51179|-81.18839|0
Laberinto|Matanzas|22.6649|-80.97049|0
Laguna Ramblazo|Matanzas|22.66972|-80.74167|0
Lagunillas|Matanzas|22.95109|-81.20954|0
Las Brisas|Matanzas|22.68063|-80.66136|0
Las Canarias|Matanzas|22.53511|-80.94694|0
Las Caobas|Matanzas|22.59641|-80.76977|0
Las Cañas|Matanzas|22.73446|-81.57499|0
Las Charcas|Matanzas|22.80065|-80.62528|0
Las Cuevas|Matanzas|23.02486|-81.55018|0
Las Delicias|Matanzas|22.98472|-81.55417|0
Las Delicias|Matanzas|22.7225|-81.03917|0
Las Guásimas|Matanzas|23.00639|-81.66972|0
Las Guásimas|Matanzas|22.65|-80.73333|0
Las Guásimas|Matanzas|22.6949|-81.46485|0
Las Jíquimas|Matanzas|22.72806|-81.11167|0
Las Maravillas|Matanzas|22.9823|-80.96995|0
Las Marías|Matanzas|22.76667|-81.28333|0
Las Marías|Matanzas|22.60083|-80.86694|0
Las Marías|Matanzas|23.02157|-81.3778|0
Las Marías|Matanzas|23.04941|-80.76538|0
Las Marías|Matanzas|22.78942|-80.7651|0
Las Marías Avícola|Matanzas|22.97833|-81.57264|0
Las Mercedes|Matanzas|22.63249|-81.53028|0
Las Morlas|Matanzas|23.19347|-81.14584|0
Las Palmas|Matanzas|22.5|-80.95|0
Las Sabanas|Matanzas|22.81667|-80.75|0
Las Seis Casitas|Matanzas|22.67496|-80.6668|0
Las Tres Ceibas|Matanzas|23.10468|-81.63062|0
Las Yaguas|Matanzas|22.9153|-80.72693|0
Lengua de Pájaros|Matanzas|22.67278|-81.065|0
León|Matanzas|22.71972|-80.98167|0
Liaño|Matanzas|22.9|-81.46667|0
Libardi|Matanzas|22.84697|-80.99937|0
Libertad|Matanzas|22.71051|-80.8853|0
Limonar|Matanzas|22.95002|-81.41113|25421
Limones|Matanzas|22.5|-80.96667|0
Llega y Pon|Matanzas|22.72249|-81.58776|0
Llerena|Matanzas|22.81667|-80.76667|0
Lombard|Matanzas|22.84361|-81.1325|0
Los Alpes|Matanzas|22.46813|-81.14665|0
Los Arabos|Matanzas|22.72959|-80.72084|12504
Los Cedros|Matanzas|22.5414|-80.75618|0
Los Cocos|Matanzas|22.97556|-81.45194|0
Los Danieles|Matanzas|22.53765|-80.99989|0
Los Elías|Matanzas|22.55|-80.83333|0
Los Hoyos|Matanzas|22.73194|-80.88167|0
Los Indios|Matanzas|22.48333|-80.86667|0
Los Jardines|Matanzas|22.61991|-81.27288|0
Los Jardines|Matanzas|22.61949|-81.27313|0
Los Ladrones|Matanzas|22.71722|-81.025|0
Los Laureles|Matanzas|22.5|-80.86667|0
Los Mameyes|Matanzas|22.9275|-81.61639|0
Los Mangos|Matanzas|22.61667|-80.85|0
Los Mangos|Matanzas|23.11667|-81.55|0
Los Mangos|Matanzas|23.01556|-81.71111|0
Los Mangos|Matanzas|22.62135|-80.68397|0
Los Molinos|Matanzas|23.01989|-81.62741|0
Los Morúas|Matanzas|23.10881|-81.29703|0
Los Paraísos|Matanzas|22.71667|-81.28333|0
Los Pinos|Matanzas|23.06667|-81.28333|0
Los Pinos|Matanzas|22.74639|-80.69389|0
Los Saez|Matanzas|22.78589|-80.6296|0
Los Salones|Matanzas|22.57304|-81.02095|0
Los Sábalos|Matanzas|22.26667|-81.11667|0
Los Sábalos|Matanzas|22.22876|-81.1106|0
Los Veneros|Matanzas|22.7625|-81.58722|0
Los Zapotes|Matanzas|22.54502|-80.91129|0
Los Álvarez|Matanzas|22.70072|-80.84912|0
Lotería|Matanzas|22.61667|-81.21667|0
Luchana|Matanzas|22.6|-81.25|0
Lugo Morejón|Matanzas|22.9349|-81.36457|0
Luis Roque|Matanzas|22.94535|-81.39323|0
Luis Torres|Matanzas|22.75|-81.33333|0
Macagua|Matanzas|22.74249|-80.69432|0
Macagual|Matanzas|22.69982|-80.75075|0
Macagual|Matanzas|22.59251|-80.83919|0
Macías|Matanzas|22.9|-81.46667|0
Madam|Matanzas|22.8413|-81.2291|0
Magdalena|Matanzas|22.92218|-81.64326|0
Maica|Matanzas|23.05361|-81.58889|0
Majagua|Matanzas|22.66667|-81.53333|0
Majagua|Matanzas|22.82586|-81.53236|0
Malbica|Matanzas|22.77527|-81.246|0
Malpica|Matanzas|22.79566|-81.28478|0
Maneadero|Matanzas|22.41156|-81.64226|0
Manga Larga|Matanzas|22.68333|-81.26667|0
Manga Larga|Matanzas|22.68858|-80.60081|0
Manguito|Matanzas|22.58688|-80.91405|3155
Manjuaríes|Matanzas|22.63465|-81.36492|0
Manuel|Matanzas|22.55|-80.98333|0
Manuelita|Matanzas|22.55|-80.95|0
Manuelito|Matanzas|22.81163|-81.40239|0
Manuelito Viejo|Matanzas|22.81706|-81.40687|0
Maravilla|Matanzas|22.7|-81.38333|0
Marcotey|Matanzas|23.06083|-81.56944|0
Margot|Matanzas|23.06294|-81.63777|0
Marquesita|Matanzas|22.76667|-80.88333|0
Martí|Matanzas|22.94691|-80.9187|13439
María|Matanzas|22.55259|-80.89328|0
María|Matanzas|22.43333|-80.71667|0
María Luisa|Matanzas|22.71457|-81.17053|0
María Teresa|Matanzas|22.73067|-80.61199|0
María de los Santos|Matanzas|22.9425|-81.18611|0
María Álvarez|Matanzas|22.98417|-81.15583|0
Matanzas|Matanzas|23.04388|-81.58284|146733
Mayoz|Matanzas|22.65|-80.8|0
Mejías|Matanzas|22.48333|-80.98333|0
Mena|Matanzas|23.06623|-81.61589|0
Mendiola|Matanzas|22.86667|-81.5|0
Mental|Matanzas|22.63333|-80.78333|0
Mercedes|Matanzas|22.61667|-80.88333|0
Mercedes|Matanzas|22.75232|-81.24197|0
Mercedita|Matanzas|22.95874|-81.13321|0
Meteoro|Matanzas|23.03917|-80.75194|0
Meteoro|Matanzas|23.03583|-80.73278|0
Mi Cuba|Matanzas|22.65458|-80.56231|0
Milagros|Matanzas|22.46667|-80.8|0
Milera|Matanzas|22.82583|-81.07917|0
Milián|Matanzas|22.89056|-81.51333|0
Minerva Duarte|Matanzas|23.00201|-81.51673|0
Miranda|Matanzas|22.48333|-80.98333|0
Molas|Matanzas|22.96083|-81.32806|0
Molina|Matanzas|22.7025|-80.80944|0
Monserrat|Matanzas|22.72083|-80.85139|0
Monte Alto|Matanzas|22.69723|-80.69117|0
Montenegro|Matanzas|22.83667|-81.07083|0
Montes|Matanzas|22.89472|-81.19806|0
Monumento|Matanzas|22.76667|-81.53333|0
Monzón|Matanzas|22.72417|-81.13722|0
Morejón|Matanzas|22.46667|-81.15|0
Morenita|Matanzas|22.73333|-81.48333|0
Mostacilla|Matanzas|22.73178|-81.03726|0
Muela Quieta|Matanzas|22.73995|-80.61091|0
Murga|Matanzas|22.45806|-81.07333|0
Máximo Gómez|Matanzas|22.90169|-81.03217|0
México|Matanzas|22.77038|-80.83459|0
Naranjal|Matanzas|22.63333|-80.85|0
Navajas|Matanzas|22.72562|-81.32353|0
Neda|Matanzas|22.77688|-80.93488|0
Negrín|Matanzas|22.6293|-80.71056|0
Nieves|Matanzas|22.86667|-81.38333|0
Niña Bonita|Matanzas|22.99421|-81.5302|0
Noda|Matanzas|22.53333|-80.76667|0
Norma|Matanzas|23.11972|-81.63778|0
Nuestra Señora del Carmen|Matanzas|22.80889|-81.56|0
Nuestra Señora del Rosario|Matanzas|23.11944|-81.60389|0
Nueva Luisa|Matanzas|22.80594|-81.25194|0
Nueve Caballerías|Matanzas|23.03248|-80.77427|0
Nuevo Oriente|Matanzas|22.58737|-80.74943|0
Occitania|Matanzas|22.71528|-80.72438|0
Ojo de Agua|Matanzas|22.46667|-80.91667|0
Ojo de Agua|Matanzas|22.53512|-80.92789|0
Olano|Matanzas|22.77917|-81.5075|0
Olimpo|Matanzas|22.87622|-81.22018|0
Oliva|Matanzas|22.81721|-81.56175|0
Olivera|Matanzas|22.71694|-81.56472|0
Orbeta|Matanzas|22.68499|-80.56397|0
Oropesa|Matanzas|22.86667|-80.86667|0
Osado|Matanzas|22.92669|-81.20902|0
Oxamendi|Matanzas|22.92071|-81.07658|0
Paciencia|Matanzas|22.9875|-81.57417|0
Palacios|Matanzas|22.43333|-80.9|0
Palestina|Matanzas|22.67215|-81.02806|0
Palma del Indio|Matanzas|22.70528|-81.62972|0
Palmarito|Matanzas|23.08333|-81.36667|0
Palmarito|Matanzas|22.65|-80.78333|0
Palmarito|Matanzas|22.4814|-80.98465|0
Palmilla|Matanzas|22.62639|-80.78033|0
Palo Seco|Matanzas|22.76807|-81.29872|0
Paloma|Matanzas|22.94639|-81.68444|0
Pantaleón|Matanzas|22.75111|-81.20806|0
Paquito Uno|Matanzas|22.40141|-80.92584|0
Paradero Villalba|Matanzas|22.85194|-81.00167|0
Paredes|Matanzas|22.93103|-80.97938|0
Parque de Las Naciones|Matanzas|23.03722|-81.53639|0
Paso del Medio|Matanzas|23.00516|-81.67256|0
Pata Casabe|Matanzas|23.06083|-81.63667|0
Paula|Matanzas|22.81667|-81.11667|0
Paulita|Matanzas|23.08333|-81.55|0
Pedernal Uno|Matanzas|22.61852|-80.86966|0
Pedernales|Matanzas|22.61667|-80.88333|0
Pedernales|Matanzas|22.58333|-80.81667|0
Pedro Betancourt|Matanzas|22.72778|-81.28872|26761
Pedroso|Matanzas|22.9675|-81.645|0
Pedroso|Matanzas|22.65013|-81.31343|0
Pellicer|Matanzas|22.56667|-80.88333|0
Pendejeras|Matanzas|23.03333|-81.31667|0
Pepilla|Matanzas|22.7575|-81.17694|0
Peralta|Matanzas|22.62748|-81.31074|0
Perdomo|Matanzas|22.92902|-80.80643|0
Perico|Matanzas|22.76889|-81.01845|24073
Perla|Matanzas|22.98889|-81.32556|0
Perla|Matanzas|22.96639|-81.33778|0
Perseverancia|Matanzas|23.03056|-81.50806|0
Perseverancia|Matanzas|22.98306|-81.41806|0
Perseverancia|Matanzas|22.76667|-81.61667|0
Petrona|Matanzas|22.98722|-81.68389|0
Petrona|Matanzas|22.91229|-81.42325|0
Peña|Matanzas|23.07897|-81.36484|0
Pica Pica|Matanzas|22.86667|-80.85|0
Pichardo|Matanzas|22.81667|-81.26667|0
Pijuan|Matanzas|22.77058|-80.95505|0
Pinar del Río|Matanzas|22.76275|-80.83666|0
Pinillos|Matanzas|22.48333|-81.1|0
Pinto Nuevo|Matanzas|22.91667|-80.9|0
Pinto Viejo|Matanzas|22.9|-80.91667|0
Pirinco|Matanzas|22.77375|-81.11865|0
Piñón|Matanzas|22.58333|-81.18333|0
Piñón|Matanzas|22.6335|-80.98929|0
Playa Girón|Matanzas|22.07067|-81.02997|149
Playa Larga|Matanzas|22.28484|-81.20527|218
Playa Larga|Matanzas|23.06071|-81.2125|0
Playa Maceo|Matanzas|22.04492|-80.96854|0
Playa Menéndez|Matanzas|23.07194|-80.80333|0
Playa Máquina|Matanzas|22.27634|-81.18105|0
Pogolotti|Matanzas|22.82306|-81.14639|0
Pogolotí|Matanzas|22.9|-81.41667|0
Pollera|Matanzas|22.42616|-80.94481|0
Ponce|Matanzas|22.96757|-81.26375|0
Ponce|Matanzas|22.98167|-81.28083|0
Ponina|Matanzas|22.76838|-80.85373|0
Ponina|Matanzas|22.76878|-80.8536|0
Porfuerza|Matanzas|22.75006|-80.94856|0
Porvenir|Matanzas|22.93502|-81.5774|0
Porvenir|Matanzas|22.58333|-80.88333|0
Potrero Viejo|Matanzas|22.78695|-81.30145|0
Pozo|Matanzas|22.51667|-80.99314|0
Pozo de San Juan|Matanzas|23.0145|-81.60225|0
Pozos de la Gracia|Matanzas|22.48333|-80.9|0
Precioso|Matanzas|23.07507|-81.29111|0
Prendes|Matanzas|22.56667|-80.98333|0
Prendes|Matanzas|22.74185|-80.7164|0
Primavera|Matanzas|22.80972|-81.22333|0
Primavera|Matanzas|22.79797|-81.03542|0
Primero de Enero|Matanzas|22.97377|-81.06711|0
Progreso de Álava|Matanzas|22.8|-80.8|0
Pueblo Nuevo|Matanzas|23.04167|-81.57639|0
Puerta de Golpe|Matanzas|22.47826|-80.96361|0
Puerto Rico Libre|Matanzas|22.73964|-81.53847|0
Punta Brava|Matanzas|22.76667|-81.33333|0
Punta Perdiz|Matanzas|22.11483|-81.11598|15
Pura y Limpia|Matanzas|22.96333|-81.27139|0
Pálpite|Matanzas|22.32554|-81.18538|0
Quemado Grande|Matanzas|22.49131|-81.0691|0
Quemado Grande|Matanzas|22.40121|-81.42984|0
Quintana|Matanzas|22.78972|-81.06917|0
Ramos|Matanzas|23.03435|-81.38135|0
Ramón Martell|Matanzas|22.98427|-81.37205|0
Rancho del Medio|Matanzas|22.88556|-81.06778|0
Ranchuelo|Matanzas|22.33333|-80.91667|0
Rayo|Matanzas|22.6|-80.8|0
Raíz del Jobo|Matanzas|22.58682|-80.9871|0
Realengo Caraballo|Matanzas|23.04861|-80.76556|0
Rebeca|Matanzas|22.63333|-80.68333|0
Recría|Matanzas|22.95393|-81.12996|0
Recuerdo|Matanzas|22.8|-80.76667|0
Recurso|Matanzas|22.70083|-81.01444|0
Reforma|Matanzas|22.8137|-81.46052|0
Regalito|Matanzas|23.0057|-81.43907|0
Reglita|Matanzas|22.74958|-81.03689|0
Reinaldo|Matanzas|22.74333|-80.97836|0
Reinoso|Matanzas|22.6|-80.85|0
René Fraga|Matanzas|22.66744|-81.01778|0
Reparto Francés|Matanzas|23.18639|-81.18333|0
Reparto La Jaiba|Matanzas|23.02582|-81.58718|0
Reserva|Matanzas|22.78705|-80.68047|0
Retama|Matanzas|22.76667|-80.8|0
Reunión|Matanzas|23.06139|-81.56583|0
Reyes|Matanzas|22.87417|-81.04639|0
Reynold García|Matanzas|22.57467|-80.94035|0
Rincón Moderno|Matanzas|23.11886|-81.63|0
Rincón del Gallo|Matanzas|22.51667|-80.83333|0
Rodeo|Matanzas|22.41221|-80.95594|0
Rolando|Matanzas|22.81077|-81.16371|0
Romero|Matanzas|22.85222|-81.07972|0
Rompe Monte|Matanzas|22.63333|-81.41667|0
Roque|Matanzas|22.78333|-81.3|0
Roque del Río|Matanzas|22.85|-80.76667|0
Roquillo|Matanzas|22.71916|-81.4005|0
Rosario|Matanzas|23.1|-81.33333|0
Rosario|Matanzas|23.08333|-81.35|0
Rosario|Matanzas|22.81667|-81.36667|0
Rosario|Matanzas|22.48333|-80.88333|0
Rosario|Matanzas|22.71818|-81.56564|0
Ruffin|Matanzas|22.97103|-80.96872|0
Río Chiquito|Matanzas|23.03218|-80.62531|0
Río Piedra|Matanzas|22.70135|-80.86899|0
Río Seco|Matanzas|22.95458|-81.7057|0
Río la Palma|Matanzas|23.01006|-80.90121|0
Sabana Grande|Matanzas|22.8|-80.58333|0
Sabana Grande|Matanzas|22.6335|-81.52538|0
Sabanazo|Matanzas|22.9|-81.36667|0
Sabanilla de la Palma|Matanzas|22.95048|-80.99463|0
Saca Piedras|Matanzas|22.66667|-81.28333|0
Salgado|Matanzas|22.82083|-81.06028|0
Salsipuedes|Matanzas|22.7838|-81.58807|0
Salvador|Matanzas|22.71549|-80.75878|0
Salé|Matanzas|23.07583|-81.28717|0
San Abraham|Matanzas|22.46667|-80.95|0
San Agustín|Matanzas|23.00256|-81.68854|0
San Agustín|Matanzas|22.81667|-80.75|0
San Agustín|Matanzas|22.70083|-81.10806|0
San Agustín|Matanzas|22.63222|-81.52056|0
San Agustín|Matanzas|22.73682|-80.93082|0
San Alejandro|Matanzas|22.5|-80.93333|0
San Alejo|Matanzas|22.66667|-80.76667|0
San Andrés|Matanzas|22.91667|-81.35|0
San Andrés|Matanzas|22.8342|-80.77912|0
San Andrés|Matanzas|22.97667|-81.49583|0
San Antonio|Matanzas|22.88333|-81.38333|0
San Antonio|Matanzas|22.74583|-81.06667|0
San Antonio|Matanzas|22.73444|-80.69333|0
San Antonio|Matanzas|22.71389|-81.005|0
San Antonio|Matanzas|22.7|-81.33333|0
San Antonio|Matanzas|22.63333|-80.66667|0
San Antonio|Matanzas|22.56667|-81.21667|0
San Antonio|Matanzas|22.61667|-80.66667|0
San Antonio|Matanzas|22.65918|-81.46796|0
San Antonio|Matanzas|22.60934|-81.2445|0
San Antonio de Valera|Matanzas|22.83833|-81.60944|0
San Antón|Matanzas|22.95174|-81.08392|0
San Armando|Matanzas|22.96472|-81.49361|0
San Blas|Matanzas|22.14051|-80.93736|0
San Carlos|Matanzas|22.93889|-81.13278|0
San Carlos|Matanzas|22.62114|-81.30073|0
San Cayetano|Matanzas|22.87496|-80.91116|0
San Cayetano|Matanzas|23.10719|-81.30155|0
San Cayetano|Matanzas|22.94639|-81.5575|0
San Cayetano|Matanzas|22.87435|-80.91066|0
San Cayetano|Matanzas|22.94333|-81.53611|0
San Celestino|Matanzas|22.6|-80.8|0
San Ciprián|Matanzas|22.48333|-80.95|0
San Claudio|Matanzas|22.83417|-81.59694|0
San Clemente|Matanzas|23.06667|-81.38333|0
San Cristóbal|Matanzas|22.90139|-81.61056|0
San Cristóbal|Matanzas|22.76639|-80.74361|0
San Diego|Matanzas|22.96111|-81.625|0
San Dionisio|Matanzas|22.55889|-81.11971|0
San Felipe|Matanzas|22.46667|-80.73333|0
San Felipe|Matanzas|23.03298|-81.48962|0
San Felipe|Matanzas|22.73223|-81.11546|0
San Francisco|Matanzas|23.03104|-81.30563|0
San Francisco|Matanzas|22.69917|-81.57694|0
San Francisco|Matanzas|22.55|-80.95|0
San Francisco|Matanzas|22.35386|-80.95808|0
San Francisco de Paula|Matanzas|22.95652|-81.65523|0
San Francisco de Semillero y las Guásimas|Matanzas|22.675|-80.72361|0
San Francisco de las Canteras|Matanzas|23.06573|-81.3468|0
San Francisco de las Guásimas|Matanzas|22.68722|-80.73917|0
San Gabriel|Matanzas|22.61667|-80.6|0
San Gregorio|Matanzas|22.7325|-80.89028|0
San Gregorio|Matanzas|22.6216|-81.42833|0
San Gregorio|Matanzas|22.56667|-80.8|0
San Hermenegildo|Matanzas|22.8|-80.73333|0
San Ignacio|Matanzas|22.65|-81.13333|0
San Ignacio|Matanzas|22.96194|-81.46528|0
San Ignacio|Matanzas|22.91067|-81.61672|0
San Ignacio|Matanzas|22.68229|-80.91567|0
San Inocente|Matanzas|22.5|-80.81667|0
San Isidro|Matanzas|22.70434|-80.93325|0
San Isidro|Matanzas|22.45091|-81.14194|0
San Joaquín|Matanzas|22.65|-81.3|0
San Joaquín|Matanzas|22.54337|-81.19928|0
San Joaquín de Mora|Matanzas|22.90225|-81.18595|0
San José|Matanzas|23.11972|-81.58028|0
San José|Matanzas|22.955|-81.2275|0
San José|Matanzas|22.87972|-81.08083|0
San José|Matanzas|22.80942|-81.48491|0
San José|Matanzas|22.76861|-81.21139|0
San José|Matanzas|22.73333|-81.46667|0
San José|Matanzas|22.72139|-80.69833|0
San José|Matanzas|22.67102|-81.01132|0
San José|Matanzas|22.65|-81.5|0
San José|Matanzas|22.61667|-80.73333|0
San José|Matanzas|22.5795|-81.18177|0
San José|Matanzas|23.01588|-81.19347|0
San José|Matanzas|22.85736|-81.25779|0
San José Mayoz|Matanzas|22.65602|-80.80416|0
San José de Boquerones|Matanzas|22.6|-80.6|0
San José de Buenavista|Matanzas|22.98083|-81.42833|0
San José de Izquierdo|Matanzas|22.98333|-81.11667|0
San José de Marcos|Matanzas|22.65489|-81.19632|0
San José de Soledad|Matanzas|22.68111|-81.05722|0
San José de la Cruz|Matanzas|22.86667|-81.41667|0
San José de los Chivos|Matanzas|22.90833|-81.19944|0
San José de los Mameyes|Matanzas|22.97195|-81.26469|0
San José de los Ramos|Matanzas|22.7997|-80.7726|0
San Juan|Matanzas|23.06611|-81.61639|0
San Juan|Matanzas|23.01049|-81.60578|0
San Juan|Matanzas|22.8175|-81.16528|0
San Juan|Matanzas|22.67667|-81.04667|0
San Juan|Matanzas|22.56667|-81.11667|0
San Juan|Matanzas|22.49889|-81.11611|0
San Juan|Matanzas|22.5033|-80.97103|0
San Juan|Matanzas|22.76667|-81.11667|0
San Juan|Matanzas|22.75458|-81.04488|0
San Juan|Matanzas|22.95004|-80.95786|0
San Juan|Matanzas|22.80565|-81.30797|0
San Juan|Matanzas|22.97717|-81.17519|0
San Juan Bautista|Matanzas|22.90736|-81.40993|0
San Juan Genética|Matanzas|22.83684|-80.74205|0
San Juan Genética|Matanzas|22.8371|-80.74244|0
San Juan Nepomuceno|Matanzas|22.95|-80.81667|0
San Juan de Cabezón|Matanzas|22.91667|-81.23333|0
San Juan de Peraza|Matanzas|22.89861|-81.10806|0
San Juan de Peraza|Matanzas|22.90972|-81.09583|0
San Juan de Sánchez|Matanzas|22.61667|-81.2|0
San Juan de Valera|Matanzas|22.84111|-81.62083|0
San Juan de Wilson|Matanzas|23.04627|-81.34463|0
San Julián|Matanzas|22.76667|-80.73333|0
San Julián|Matanzas|22.63799|-80.79743|0
San Laureano|Matanzas|22.98139|-81.32607|0
San Lorenzo|Matanzas|23.05922|-81.23524|0
San Lorenzo|Matanzas|22.98472|-81.45167|0
San Lorenzo|Matanzas|22.90972|-81.59333|0
San Lorenzo del Mangal|Matanzas|22.63333|-80.75|0
San Lucas|Matanzas|22.56667|-81.08333|0
San Luciano|Matanzas|22.70028|-80.69472|0
San Luis|Matanzas|22.5|-81.1|0
San Luis|Matanzas|22.48333|-81.03333|0
San Luis|Matanzas|22.89059|-80.88656|0
San Luis|Matanzas|22.65472|-81.23139|0
San Manuel|Matanzas|22.85|-81.43333|0
San Manuel|Matanzas|22.83|-81.06028|0
San Manuel|Matanzas|22.78333|-80.65|0
San Manuel|Matanzas|22.58333|-81.15|0
San Manuel|Matanzas|22.59472|-80.68778|0
San Manuel|Matanzas|22.55|-81.05|0
San Manuel|Matanzas|22.94882|-81.12339|0
San Martín|Matanzas|23.01417|-81.52028|0
San Martín|Matanzas|22.83333|-80.91667|0
San Martín|Matanzas|22.79416|-80.93485|0
San Miguel|Matanzas|22.71913|-81.36819|0
San Miguel|Matanzas|23.14504|-81.60078|0
San Miguel|Matanzas|22.96861|-81.22944|0
San Miguel|Matanzas|22.88083|-81.57361|0
San Miguel|Matanzas|22.8|-80.71667|0
San Miguel|Matanzas|22.4|-80.96667|0
San Miguel|Matanzas|23.04837|-81.6487|0
San Miguel de Azopardo|Matanzas|22.71917|-81.36778|0
San Miguel de Camaraza|Matanzas|22.89831|-81.57237|0
San Miguel de los Baños|Matanzas|22.85229|-81.33329|0
San Pablo|Matanzas|22.86878|-81.17685|0
San Pablo|Matanzas|22.52537|-80.91572|0
San Pablo|Matanzas|23.1117|-81.29128|0
San Pedro|Matanzas|23.01083|-81.58056|0
San Pedro|Matanzas|22.94917|-81.56111|0
San Pedro|Matanzas|22.48147|-81.02176|0
San Pedro|Matanzas|22.93662|-81.37233|0
San Pedro de Mayabón|Matanzas|22.69489|-80.59905|0
San Rafael|Matanzas|23.06667|-81.35|0
San Rafael|Matanzas|23.03333|-81.56667|0
San Rafael|Matanzas|22.90244|-81.44927|0
San Rafael|Matanzas|22.79167|-81.03361|0
San Rafael|Matanzas|22.7458|-81.42718|0
San Rafael|Matanzas|22.55|-81.08333|0
San Rafael|Matanzas|22.55|-80.78333|0
San Rafael|Matanzas|22.52547|-80.8673|0
San Rafael|Matanzas|22.74583|-81.4275|0
San Rafael|Matanzas|22.54922|-81.21036|0
San Ramón|Matanzas|23.02722|-80.63833|0
San Ramón|Matanzas|22.8|-80.76667|0
San Ramón|Matanzas|22.65774|-81.12472|0
San Ramón|Matanzas|22.51349|-80.85161|0
San Ramón|Matanzas|22.73277|-81.11241|0
San Ramón|Matanzas|22.44084|-80.92364|0
San Roque|Matanzas|23.08803|-81.56082|0
San Severino|Matanzas|22.73194|-80.65861|0
San Vicente|Matanzas|22.9|-80.85|0
San Vicente|Matanzas|22.8424|-81.11829|0
San Vicente|Matanzas|22.84259|-81.11791|0
San Vicente|Matanzas|22.99252|-81.17181|0
San Vicente|Matanzas|22.63787|-81.15924|0
San Álvaro|Matanzas|22.45|-80.65|0
Santa Agustina|Matanzas|22.94159|-81.26493|0""",
        """Santa Ana|Matanzas|22.92444|-81.32167|0
Santa Ana|Matanzas|22.70806|-80.68611|0
Santa Ana|Matanzas|22.9361|-81.59593|0
Santa Ana|Matanzas|22.96779|-80.9448|0
Santa Ana de Caballero|Matanzas|22.85|-81.4|0
Santa Apolonia|Matanzas|22.70139|-81.55917|0
Santa Beatriz|Matanzas|22.76667|-80.73333|0
Santa Bárbara|Matanzas|22.68018|-81.01534|0
Santa Bárbara de Perera|Matanzas|22.61389|-80.725|0
Santa Catalina|Matanzas|22.60861|-80.92167|0
Santa Catalina|Matanzas|22.91124|-81.00839|0
Santa Catalina|Matanzas|22.72139|-81.04889|0
Santa Dolores|Matanzas|22.6656|-81.46742|0
Santa Elena|Matanzas|22.96694|-81.52778|0
Santa Elena|Matanzas|22.77713|-80.99626|0
Santa Elena|Matanzas|22.71612|-80.96301|0
Santa Elvira|Matanzas|22.91953|-80.95123|0
Santa Elvira Vieja|Matanzas|22.91667|-80.91667|0
Santa Eugenia|Matanzas|22.63333|-81.5|0
Santa Eulalia|Matanzas|22.48333|-80.8|0
Santa Felicia|Matanzas|22.81476|-80.75795|0
Santa Gertrudis|Matanzas|22.81845|-80.85235|0
Santa Gertrudis|Matanzas|22.88333|-80.95|0
Santa Gertrudis|Matanzas|22.81914|-80.8517|0
Santa Gertrudis|Matanzas|22.77967|-81.03837|0
Santa Gertrudis|Matanzas|22.9895|-81.71882|0
Santa Gertrudis|Matanzas|22.71754|-81.05576|0
Santa Herminia|Matanzas|22.73409|-80.65549|0
Santa Inés|Matanzas|22.96806|-81.46306|0
Santa Inés|Matanzas|22.95167|-81.45833|0
Santa Inés|Matanzas|22.72472|-80.68028|0
Santa Inés|Matanzas|22.63333|-81.5|0
Santa Inés|Matanzas|22.8009|-81.60183|0
Santa Inés Begonia|Matanzas|23.05861|-81.57361|0
Santa Irene|Matanzas|22.55|-80.98333|0
Santa Isabel|Matanzas|22.87306|-81.12139|0
Santa Isabel|Matanzas|22.84194|-81.06333|0
Santa Isabel|Matanzas|22.73333|-80.66611|0
Santa Isabel|Matanzas|22.55|-81.15|0
Santa Leonarda|Matanzas|22.8|-80.75|0
Santa Lucía|Matanzas|22.68361|-80.66028|0
Santa Marina|Matanzas|22.785|-81.61778|0
Santa Marta|Matanzas|23.10531|-81.28286|0
Santa María|Matanzas|23.05|-81.31667|0
Santa María|Matanzas|22.96972|-81.70667|0
Santa María|Matanzas|22.95|-81.26667|0
Santa Mónica|Matanzas|23.03333|-80.71667|0
Santa Palomina|Matanzas|22.73028|-80.67139|0
Santa Rita|Matanzas|22.48333|-80.95|0
Santa Rita|Matanzas|22.73214|-80.75561|0
Santa Rita|Matanzas|22.93213|-81.04159|0
Santa Rosa|Matanzas|22.92361|-81.34167|0
Santa Rosa|Matanzas|22.91164|-81.14015|0
Santa Rosa|Matanzas|22.75|-80.7|0
Santa Rosa|Matanzas|22.76466|-81.237|0
Santa Rosa|Matanzas|22.73972|-80.88389|0
Santa Rosa|Matanzas|22.65|-81.25|0
Santa Rosa|Matanzas|22.55|-80.81667|0
Santa Rosa|Matanzas|22.48333|-81.01667|0
Santa Rosa|Matanzas|23.09891|-81.36428|0
Santa Rosa|Matanzas|22.97484|-81.71574|0
Santa Rosa|Matanzas|22.80737|-81.51176|0
Santa Rosa|Matanzas|22.76531|-81.23526|0
Santa Rosalía|Matanzas|22.85|-80.8|0
Santa Rosalía|Matanzas|22.8|-80.76667|0
Santa Rosalía|Matanzas|22.75|-81.4|0
Santa Rosalía|Matanzas|22.70611|-81.04528|0
Santa Sofía|Matanzas|22.73844|-81.17554|0
Santa Sofía|Matanzas|22.73889|-81.17528|0
Santa Susana|Matanzas|22.71528|-81.03194|0
Santa Teresa|Matanzas|22.8|-81.36667|0
Santa Teresa|Matanzas|22.33333|-80.9|0
Santa Teresa|Matanzas|22.31667|-81.16667|0
Santa Teresa|Matanzas|22.58361|-81.07278|0
Santa Teresa|Matanzas|22.44411|-80.95942|0
Santa Teresa|Matanzas|23.12676|-81.54359|0
Santa Teresa|Matanzas|22.70011|-80.82126|0
Santa Victoria|Matanzas|22.7481|-81.39235|0
Santa Ángela|Matanzas|22.69222|-80.8875|0
Santana|Matanzas|22.85|-81.38333|0
Santiago|Matanzas|22.79401|-80.78964|0
Santiago|Matanzas|22.79419|-80.78831|0
Santiago Alvárez|Matanzas|22.73639|-80.61167|0
Santo Domingo|Matanzas|22.47386|-80.72674|0
Santo Tomás|Matanzas|22.6875|-81.465|0
Santo Tomás|Matanzas|22.40623|-81.44519|0
Saratoga|Matanzas|22.85782|-81.42488|0
Sardiñas|Matanzas|22.65|-81.35|0
Sardiñas|Matanzas|22.46667|-80.83333|0
Seborucal|Matanzas|22.86278|-81.06583|0
Seborucal|Matanzas|22.55102|-80.98537|0
Seis de Agosto|Matanzas|22.61982|-80.88835|0
Sepúlveda|Matanzas|22.72944|-81.12472|0
Serafina|Matanzas|22.71991|-80.82765|0
Sergio González|Matanzas|22.76338|-80.97256|0
Siguagua|Matanzas|23.00194|-81.16056|0
Siguapa|Matanzas|23.1059|-81.27766|0
Sin Nombre de Cerice|Matanzas|22.76667|-80.73333|0
Sitierías del Rincón|Matanzas|22.7125|-81.07778|0
Sitio Vianda|Matanzas|22.63061|-81.11077|0
Sitio de Viandas|Matanzas|22.7409|-81.60426|0
Sitios|Matanzas|22.75|-80.68333|0
Sobrado|Matanzas|22.70806|-80.67722|0
Socorro|Matanzas|22.65892|-81.34224|0
Soledad|Matanzas|22.55|-80.85|0
Soledad|Matanzas|22.81667|-81.13333|0
Solitario|Matanzas|22.91095|-81.36344|0
Solís|Matanzas|22.47505|-80.95235|0
Solís Viejo|Matanzas|22.9434|-80.89733|0
Soplillar|Matanzas|22.29184|-81.15346|0
Sordo Viejo|Matanzas|22.91667|-80.86667|0
Sotolongo|Matanzas|22.75|-80.56667|0
Souvenir|Matanzas|22.7417|-80.89319|0
Sucesión de Herrera|Matanzas|22.56667|-80.55|0
Sumidero|Matanzas|22.92773|-81.35345|0
Surís|Matanzas|22.80667|-81.08861|0
Sácale Punta|Matanzas|22.88333|-80.76667|0
Tasajito|Matanzas|22.51667|-80.8|0
Tejar|Matanzas|22.45|-80.91667|0
Telégrafo|Matanzas|22.92062|-80.92029|0
Tembladera|Matanzas|22.88081|-80.85452|0
Tentativa|Matanzas|22.79234|-81.05949|0
Teran|Matanzas|22.78278|-81.16861|0
Tesoro|Matanzas|22.53333|-80.85|0
Tierras Nuevas|Matanzas|22.49142|-80.65378|0
Tinguaro|Matanzas|22.76667|-80.96667|0
Tomeguín|Matanzas|22.81956|-81.05649|0
Tomás Reyes|Matanzas|22.78333|-81.28333|0
Torre|Matanzas|22.5|-80.85|0
Torriente|Matanzas|22.71067|-81.19407|0
Torriente|Matanzas|22.5916|-81.24273|0
Tosca|Matanzas|22.90069|-81.26084|0
Tranquera|Matanzas|22.06667|-80.6|0
Tres Hermanos|Matanzas|22.46667|-80.81667|0
Tres Marías|Matanzas|22.5|-80.96667|0
Trinidad de Guedes|Matanzas|22.79598|-81.50192|0
Triunfo|Matanzas|22.97889|-81.36417|0
Triunvirato|Matanzas|22.93413|-81.5121|0
Triángulo|Matanzas|22.97694|-81.42889|0
Tránsito|Matanzas|22.93889|-81.38083|0
Turrón|Matanzas|23.1|-81.36667|0
Tínima|Matanzas|22.53333|-80.8|0
Tínima|Matanzas|22.52238|-80.81617|0
Unión de Fernández|Matanzas|22.69635|-81.1374|0
Unión de Reyes|Matanzas|22.79528|-81.53685|33646
Urumea|Matanzas|22.7275|-80.85806|0
Urumea|Matanzas|22.65|-80.86667|0
Valdes|Matanzas|22.93848|-80.92145|0
Valdivieso|Matanzas|23.0471|-80.77596|0
Valiente|Matanzas|22.78917|-81.57028|0
Valladares|Matanzas|22.7456|-81.58184|0
Varadero|Matanzas|23.15678|-81.24441|20000
Vega|Matanzas|23.08913|-81.28493|0
Veintiocho de Octubre|Matanzas|23.05047|-80.77002|0
Vellocino|Matanzas|22.89415|-81.5936|0
Vellocino|Matanzas|22.89496|-81.59186|0
Venero Feo|Matanzas|22.06667|-80.68333|0
Versalles|Matanzas|23.05|-81.57222|0
Viciedo|Matanzas|22.89|-81.52028|0
Victoria|Matanzas|22.68306|-80.56722|0
Vidal|Matanzas|22.76667|-80.68333|0
Villalba|Matanzas|22.85209|-81.00092|0
Villena|Matanzas|22.41464|-81.00472|0
Viradero|Matanzas|22.11642|-81.01218|0
Virginia|Matanzas|22.99306|-81.60083|0
Vista Alegre|Matanzas|23.04639|-81.59556|0
Vista Hermosa|Matanzas|22.65|-81.51667|0
Vista Hermosa|Matanzas|22.64452|-81.42585|0
Vizcaya|Matanzas|22.77671|-80.82252|0
Vizcaya|Matanzas|22.77654|-80.8224|0
Voladoras|Matanzas|22.56806|-80.52222|0
Víctor Falcón|Matanzas|22.69963|-81.5763|0
Wajay|Matanzas|22.83944|-81.67389|0
William Soler|Matanzas|22.64489|-81.13903|0
Yara|Matanzas|22.50722|-80.79472|0
Yaya|Matanzas|22.51667|-80.76667|0
Yince|Matanzas|22.83111|-81.3|0
Zana Batey|Matanzas|22.81667|-81.01667|0
Zapato|Matanzas|22.96827|-80.8191|0
Zapote|Matanzas|22.6082|-81.26673|0
Zar|Matanzas|22.58333|-81.11667|0
Zarabanda|Matanzas|22.38395|-81.01383|0
Zayas|Matanzas|22.73097|-81.44914|0
Zequeira|Matanzas|22.89385|-81.43808|0
Zorrilla|Matanzas|22.74721|-80.66308|0
Zuarnaba|Matanzas|22.75|-80.71667|0
Ácana|Matanzas|22.90058|-81.54035|0
Abascal|Mayabeque|23.05|-81.86667|0
Acosta|Mayabeque|22.96667|-82.26667|0
Acueducto|Mayabeque|22.71667|-82.3|0
Agraria|Mayabeque|22.71667|-82.36667|0
Agrimensor|Mayabeque|22.78027|-82.16507|0
Aguacate|Mayabeque|22.98342|-81.82306|0
Aguas Claras|Mayabeque|22.86657|-82.1491|0
Aguirre|Mayabeque|22.96715|-81.97306|0
Ajicón|Mayabeque|22.71296|-81.85334|0
Aldama|Mayabeque|22.94772|-82.13297|0
Aleida|Mayabeque|22.83917|-81.81778|0
Alfaro|Mayabeque|22.75|-82.43333|0
Algibe|Mayabeque|22.97082|-82.22944|0
Aljovín|Mayabeque|22.8014|-82.23085|0
Almeida|Mayabeque|22.73333|-82.4|0
Alturas del Valle|Mayabeque|22.87756|-82.06586|0
Amistad Mayoni|Mayabeque|22.84291|-82.00544|0
Amistad con Los Pueblos|Mayabeque|22.83462|-81.99675|0
Angelita|Mayabeque|22.87389|-81.92861|0
Anita|Mayabeque|22.93333|-82.43333|0
Anseimo|Mayabeque|23.05|-82.11667|0
Antiguo Ingenio|Mayabeque|22.73333|-82.13333|0
Antiguo Ingenio Averhoff|Mayabeque|22.98333|-81.85|0
Antonio Fabián|Mayabeque|22.66667|-81.6|0
Aranguito|Mayabeque|22.76667|-82.11667|0
Arcos de Canasí|Mayabeque|23.1124|-81.78235|0
Armenteros|Mayabeque|22.85556|-81.98806|0
Armenteros|Mayabeque|23.00552|-81.88848|0
Armona|Mayabeque|23.04235|-81.74716|0
Armona|Mayabeque|23.04231|-81.74709|0
Armonía|Mayabeque|22.76694|-81.83389|0
Arroyo Bermejo|Mayabeque|23.14807|-81.82228|0
Arroyo de Caimito|Mayabeque|22.9|-82.36667|0
Aurelio Pérez|Mayabeque|22.91111|-81.84278|0
Ave María|Mayabeque|22.79667|-81.89361|0
Ayala|Mayabeque|22.89657|-82.01394|0
Ayala|Mayabeque|22.89694|-82.01324|0
Babiney|Mayabeque|22.885|-82.2725|0
Bahuma Flete|Mayabeque|22.78083|-82.06028|0
Bainoa|Mayabeque|23.01776|-81.94067|0
Bainoa|Mayabeque|23.01686|-81.94059|0
Banquito|Mayabeque|22.73611|-81.89306|0
Barroso|Mayabeque|22.78333|-81.95583|0
Batabanó|Mayabeque|22.71736|-82.29006|13832
Batalla|Mayabeque|22.74472|-81.99694|0
Batey Nuevo|Mayabeque|22.75469|-82.01285|0
Baudilia|Mayabeque|22.73333|-82.4479|0
Bejucal|Mayabeque|22.92832|-82.38875|18123
Bella Unión|Mayabeque|22.73333|-82.45|0
Bella Vista|Mayabeque|23.11667|-81.76667|0
Bello Indio|Mayabeque|22.69799|-82.03791|0
Benítez|Mayabeque|22.75|-82.38333|0
Berriel|Mayabeque|22.73333|-82.31667|0
Bizarrón|Mayabeque|22.80561|-82.0294|0
Boca de Canasí|Mayabeque|23.13767|-81.7824|0
Boca de Jaruco|Mayabeque|23.17779|-82.01231|0
Boca de Jibacoa|Mayabeque|23.14607|-81.8638|0
Bodega Azcaratico|Mayabeque|22.73333|-82.23333|0
Bodega Caimán|Mayabeque|22.73333|-82.25|0
Bolaños|Mayabeque|23.05|-81.85|0
Bolois|Mayabeque|23.09176|-81.76433|0
Boris Luis Santa Coloma|Mayabeque|22.90806|-81.87462|0
Bosmenier|Mayabeque|22.96667|-82.1|0
Bosmenier|Mayabeque|22.95|-82.1|0
Buenaventura|Mayabeque|22.90611|-81.91556|0
Buenaventura|Mayabeque|22.88036|-82.37909|0
Buenos Aires|Mayabeque|22.91667|-82.38333|0
Cabrera|Mayabeque|22.91667|-82.41667|0
Cacho|Mayabeque|23.05|-82.0|0
Cafetal|Mayabeque|22.75|-82.28333|0
Cafetal|Mayabeque|22.98068|-82.23559|0
Cafetal del Padre|Mayabeque|22.86567|-81.74352|0
Caimito|Mayabeque|22.73056|-81.87222|0
Caleras|Mayabeque|22.97722|-81.71694|0
Camacho|Mayabeque|22.72518|-82.36416|0
Camarones|Mayabeque|23.05129|-81.7926|0
Camilo Cienfuegos|Mayabeque|23.13004|-81.94508|0
Camoa|Mayabeque|22.98419|-82.17744|0
Campillo|Mayabeque|22.80222|-81.87111|0
Campo Alegre|Mayabeque|23.047|-81.86106|0
Cantón|Mayabeque|22.78013|-82.12707|0
Caobi|Mayabeque|22.68333|-81.8|0
Caraballo|Mayabeque|23.0602|-81.9176|0
Caraballo|Mayabeque|22.79256|-82.05826|0
Carmen|Mayabeque|22.9|-82.1|0
Carmen Osua|Mayabeque|22.89276|-82.11212|0
Carmita|Mayabeque|22.85|-82.26667|0
Carolina|Mayabeque|22.94163|-81.90108|0
Casa Blanca|Mayabeque|22.81667|-82.36667|0
Casiguas|Mayabeque|22.98715|-82.00031|0
Castilla|Mayabeque|22.98333|-82.05|0
Castilla|Mayabeque|23.05776|-82.07759|0
Casualidad|Mayabeque|22.9075|-81.905|0
Casualidad|Mayabeque|22.85|-82.33333|0
Catalina|Mayabeque|22.86667|-82.38333|0
Catalina de Güines|Mayabeque|22.92714|-81.97728|0
Cayajabos|Mayabeque|22.89095|-81.78282|0
Cañada Prieta|Mayabeque|23.05|-81.9|0
Ceballos|Mayabeque|22.9|-82.15|0
Ceiba del Conde|Mayabeque|22.85|-82.36667|0
Ceibón y Castillo|Mayabeque|22.94014|-82.24215|0
Cementerio|Mayabeque|22.92171|-81.86944|0
Cervantes|Mayabeque|23.0|-81.905|0
Chambolí|Mayabeque|22.88452|-81.84401|0
Chicharón|Mayabeque|22.81722|-81.85194|0
Chirigota|Mayabeque|23.05|-82.1|0
Cielo Claro|Mayabeque|23.13333|-81.85|0
Clara González|Mayabeque|23.01667|-82.21667|0
Clarita|Mayabeque|22.74861|-81.97889|0
Clodomira|Mayabeque|22.96004|-82.14311|0
Coca|Mayabeque|22.88333|-82.08333|0
Cocos|Mayabeque|22.85|-82.01667|0
Colmenar|Mayabeque|22.81972|-81.91333|0
Colmenar|Mayabeque|22.76778|-81.98639|0
Concordia|Mayabeque|22.89472|-81.835|0
Concordia|Mayabeque|22.90167|-81.82083|0
Concuní|Mayabeque|23.12009|-81.82614|0
Conformidad|Mayabeque|22.9|-82.45|0
Congojas|Mayabeque|22.73415|-82.02552|0
Consuelo|Mayabeque|22.95374|-82.18671|0
Copinger|Mayabeque|22.94707|-82.23993|0
Coral|Mayabeque|22.95|-81.95|0
Cote|Mayabeque|22.97089|-82.22485|0
Cotilla Dos|Mayabeque|22.92684|-82.16163|0
Cotilla Dos|Mayabeque|22.92701|-82.16091|0
Cotilla Uno|Mayabeque|22.93316|-82.16162|0
Cotorra|Mayabeque|23.01667|-81.7|0
Covadonga|Mayabeque|22.93333|-82.33333|0
Cruz|Mayabeque|22.86345|-82.01342|0
Cruz Colorada|Mayabeque|22.85|-82.38333|0
Cruz Verde|Mayabeque|22.91667|-82.35|0
Cuatro Caballerías|Mayabeque|22.76667|-82.03333|0
Cuatro Caminos|Mayabeque|23.1|-81.91667|0
Cuatro Caminos|Mayabeque|22.89981|-82.38305|0
Cuatro Caminos Majana|Mayabeque|23.1112|-82.06225|0
Cuba-México|Mayabeque|22.8245|-81.93701|0
Cuellita|Mayabeque|22.93333|-82.1|0
Cuevas de Maguan|Mayabeque|22.85139|-82.14666|0
Cumbre Chiquita|Mayabeque|22.91667|-82.13333|0
Cumbre Hermosa|Mayabeque|22.91962|-82.14736|0
Curva Sosa|Mayabeque|23.0242|-81.84934|0
Cuzco Las Cañas|Mayabeque|22.69773|-81.57778|0
Delicias|Mayabeque|22.88333|-82.43333|0
Desamparados|Mayabeque|22.88472|-81.92361|0
Desengaño|Mayabeque|22.85|-81.71667|0
Desquite|Mayabeque|23.01667|-81.95|0
Desquite|Mayabeque|23.11613|-81.75612|0
Diecinueve de Abril|Mayabeque|22.84398|-82.36412|0
Diecisiete de Mayo|Mayabeque|22.81155|-82.33275|0
Dificultad|Mayabeque|22.8|-82.35|0
División|Mayabeque|22.83333|-82.0|0
Dolores|Mayabeque|23.13333|-81.75|0
Dolores|Mayabeque|22.85|-82.05|0
Dolores|Mayabeque|22.94579|-82.13914|0
Don Martín|Mayabeque|23.0|-82.01667|0
Dos Amigos|Mayabeque|22.88333|-82.38333|0
Dos de Mayo|Mayabeque|22.7385|-81.74105|0
Durán|Mayabeque|22.81139|-82.26194|0
Economía|Mayabeque|22.96667|-81.76667|0
Economía|Mayabeque|22.88194|-81.9625|0
El Activo|Mayabeque|22.98565|-81.80146|0
El Aguacate|Mayabeque|22.85631|-82.32792|0
El Barbudo|Mayabeque|22.77603|-81.98713|0
El Caguazo|Mayabeque|22.92682|-82.36272|0
El Caney|Mayabeque|22.71086|-81.6485|0
El Cangre|Mayabeque|22.85716|-81.92522|0
El Caribe|Mayabeque|23.16914|-82.07524|0
El Carmen|Mayabeque|23.02871|-81.95988|0
El Colorado|Mayabeque|23.03348|-81.9254|0
El Comino|Mayabeque|23.11515|-81.94789|0
El Compromiso|Mayabeque|22.83333|-82.36667|0
El Conde|Mayabeque|23.08761|-81.95578|0
El Coraje|Mayabeque|22.81667|-82.43333|0
El Cuatro|Mayabeque|22.88561|-82.07351|0
El Cuchillo|Mayabeque|22.77377|-81.8925|0
El DAP|Mayabeque|22.88601|-82.28277|0
El Encanto|Mayabeque|23.12853|-81.70977|0
El Encanto|Mayabeque|23.12586|-81.71159|0
El Fraile|Mayabeque|23.15388|-81.87466|0
El Inglés|Mayabeque|22.705|-81.70444|0
El Jobo|Mayabeque|22.78833|-81.86083|0
El Juguete|Mayabeque|23.08333|-81.95|0
El Mamey|Mayabeque|22.82009|-81.91928|0
El Marey|Mayabeque|23.04549|-81.8525|0
El Martillo|Mayabeque|22.77417|-81.98444|0
El Mortuorio|Mayabeque|22.76667|-82.36667|0
El Mudo|Mayabeque|22.9315|-81.92693|0
El Navío|Mayabeque|22.83458|-82.19939|0
El Negro|Mayabeque|22.73333|-82.18333|0
El Palomo|Mayabeque|23.06667|-81.93333|0
El Perú|Mayabeque|23.01348|-82.06284|0
El Pino|Mayabeque|23.09651|-81.91626|0
El Prodigio|Mayabeque|22.99414|-82.15382|0
El Rayo|Mayabeque|22.93069|-82.29744|0
El Recurso|Mayabeque|22.77803|-81.86054|0
El Reguite|Mayabeque|22.85861|-81.89917|0
El Resplandor|Mayabeque|22.80606|-82.01391|0
El Rob|Mayabeque|22.9|-82.06667|0
El Roble|Mayabeque|22.94564|-81.89242|0
El Roble|Mayabeque|22.99399|-82.2066|0
El Rosario|Mayabeque|22.80287|-82.18629|0
El Rubio|Mayabeque|23.07066|-81.86509|0
El Seborucal|Mayabeque|23.00333|-81.72111|0
El Sopapo|Mayabeque|22.78122|-82.26532|0
El Tanque|Mayabeque|22.88519|-82.40949|0
El Tomate|Mayabeque|22.7055|-82.29593|0
El Vecino|Mayabeque|22.84556|-81.85722|0
El Volcán|Mayabeque|22.93756|-82.29559|0
El Volcán|Mayabeque|22.93806|-82.29667|0
Elizondo|Mayabeque|22.98333|-82.18333|0
Emilia|Mayabeque|22.77028|-81.98111|0
Emilia González|Mayabeque|23.06667|-82.51667|0
Emilio|Mayabeque|22.9213|-82.21465|0
Entronque|Mayabeque|22.93479|-81.80874|0
Escaleras de Jaruco|Mayabeque|23.03221|-82.10593|0
Esperanza|Mayabeque|22.94167|-82.325|0
Esperanza|Mayabeque|23.03509|-81.85063|0
Estaca|Mayabeque|22.81667|-82.15|0
Estilita|Mayabeque|22.76667|-82.15|0
Facenda|Mayabeque|23.05694|-81.76584|0
Flor de Itabo|Mayabeque|22.95047|-81.83867|0
Flor del Café|Mayabeque|22.9|-82.45|0
Florentino|Mayabeque|22.99044|-81.81761|0
Foco|Mayabeque|22.94119|-81.79055|0
Fundamento|Mayabeque|23.01833|-82.14556|0
Fundora|Mayabeque|22.96667|-81.91667|0
Galera|Mayabeque|22.96028|-81.74056|0
Galera Buen Retiro|Mayabeque|22.95|-81.73333|0
Gamarra|Mayabeque|22.87205|-82.05649|0
Gamarra|Mayabeque|22.87216|-82.05629|0
Ganuza|Mayabeque|22.92454|-82.11091|0
Garrido|Mayabeque|22.71667|-82.03333|0
Garrobal|Mayabeque|22.78333|-82.01667|0
Garzon|Mayabeque|22.81418|-82.14465|0
Gavilán Nuevo|Mayabeque|22.95914|-82.32478|0
Gazmuri|Mayabeque|23.05|-81.85|0
Grúa Primavera|Mayabeque|22.73333|-81.86667|0
Guaicanamar|Mayabeque|23.08738|-82.05944|0
Guajenes|Mayabeque|22.78658|-82.10305|0
Guanaga|Mayabeque|22.95459|-82.14011|0
Guanaja|Mayabeque|23.07833|-82.06944|0
Guanamón de Armenteros|Mayabeque|22.72264|-81.94639|0
Guanamón de Herrera|Mayabeque|22.72444|-81.79585|0
Guanasaco|Mayabeque|22.73333|-82.08333|0
Guara|Mayabeque|22.81|-82.20306|0
Guatao|Mayabeque|23.00207|-82.49685|0
Guayabal|Mayabeque|22.85639|-81.92583|0
Guayabal|Mayabeque|22.99887|-82.16945|0
Guayabal|Mayabeque|22.95184|-82.24673|0
Güines|Mayabeque|22.83837|-82.02673|68935
Güiro Boñigal|Mayabeque|22.79926|-82.40427|0
Güiro Marrero|Mayabeque|22.78246|-82.37486|0
Hacienda Bayamo|Mayabeque|22.9|-82.2|0
Hershey|Mayabeque|23.15|-82.0|0
Héctor Molina|Mayabeque|22.75989|-81.8859|0
Inglés|Mayabeque|22.74427|-82.18277|0
Irure|Mayabeque|23.01667|-82.01667|0
Izquierdo|Mayabeque|22.75619|-82.07492|0
Jagüeycito|Mayabeque|22.7145|-81.73567|0
Jalongo|Mayabeque|23.05|-81.85|0
Jamaica|Mayabeque|22.97559|-82.16852|15000
Jaruco|Mayabeque|23.044|-82.00919|20207
Jesús Menéndez|Mayabeque|22.96975|-81.82187|0
Jibacoa del Norte|Mayabeque|23.11337|-81.87398|0
Jicotea|Mayabeque|22.78333|-82.2|0
Jicotea|Mayabeque|22.74806|-81.92|0
Jimaguas|Mayabeque|22.75333|-81.79444|0
Jiquiabo|Mayabeque|23.12418|-82.0014|0
Jocuma|Mayabeque|22.93333|-82.0|0
Jorge|Mayabeque|22.83333|-82.46667|0
Josefa|Mayabeque|22.8|-82.43333|0
Josefita|Mayabeque|22.86639|-81.92056|0
Juan|Mayabeque|22.8|-82.13333|0
Juan Abrahantes|Mayabeque|22.99976|-81.90586|0
Juan Abrahantes|Mayabeque|22.99989|-81.90519|0
Juan Borrell|Mayabeque|22.75|-82.03333|0
Juan Borrell|Mayabeque|22.71087|-82.05634|0
Juan Díaz|Mayabeque|22.73639|-82.2825|0
Juan de la Cruz|Mayabeque|22.7|-82.05|0
Juan de la Cruz|Mayabeque|22.7|-82.03333|0
Juana Abrahantes|Mayabeque|23.03333|-81.86667|0
Juana María|Mayabeque|23.03333|-82.01667|0
Juanelo|Mayabeque|22.73333|-82.4|0
Julio Antonio Mella|Mayabeque|23.00324|-82.20947|0
Julián García|Mayabeque|22.86252|-82.04908|0
La Aguada|Mayabeque|22.79788|-81.82318|0
La Alianza|Mayabeque|22.78639|-81.83944|0
La Angelita|Mayabeque|22.93086|-82.02823|0
La Antonia|Mayabeque|23.00424|-81.82594|0
La Antonia|Mayabeque|23.00454|-81.82552|0
La Asunción|Mayabeque|22.97959|-82.14085|0
La Aurora|Mayabeque|22.89167|-82.42222|0
La Bija|Mayabeque|22.88541|-81.71179|0
La Botina|Mayabeque|23.06397|-81.80336|0
La Campana|Mayabeque|23.11194|-81.71778|0
La Cardona|Mayabeque|22.78671|-82.29738|0
La Caridad|Mayabeque|22.82833|-81.81694|0
La Caridad|Mayabeque|22.97885|-82.22454|0
La Carmencita|Mayabeque|22.88333|-82.38333|0
La Casita|Mayabeque|22.77444|-81.88528|0
La Casualidad|Mayabeque|23.0|-82.21667|5110
La Catalina|Mayabeque|22.9|-82.01667|0
La Ceiba|Mayabeque|22.98837|-82.14882|0
La Ceiba|Mayabeque|22.94682|-82.21255|0
La Chapa|Mayabeque|22.83487|-82.41003|0
La Charca|Mayabeque|22.84522|-82.16896|0
La Comandancia|Mayabeque|22.9477|-82.11633|0
La Concepción|Mayabeque|22.83459|-82.28727|0
La Conchita|Mayabeque|23.05|-82.51667|0
La Conchita|Mayabeque|22.8|-82.4|0
La Coubre|Mayabeque|22.79324|-82.27358|0
La Cubana|Mayabeque|23.0|-82.13333|0
La Demajagua|Mayabeque|22.7943|-81.90809|0
La Embajada|Mayabeque|22.93963|-82.39934|0
La Encrucijada|Mayabeque|22.94402|-82.15638|0
La Esperanza|Mayabeque|22.82752|-81.71535|0
La Esperanza|Mayabeque|22.94775|-82.32165|0
La Esperanza|Mayabeque|22.92617|-81.95424|0
La Esperanza|Mayabeque|22.85562|-81.94334|0
La Esperanza|Mayabeque|22.92613|-81.95426|0
La Esperanza|Mayabeque|22.89562|-81.79873|0
La Espirituana|Mayabeque|22.71667|-82.43333|0
La Estrella|Mayabeque|22.81955|-82.34912|0
La Fe|Mayabeque|22.90667|-81.76556|0
La Filomena|Mayabeque|22.74722|-82.24339|0
La Gloria|Mayabeque|22.96667|-82.4|0
La Gloria|Mayabeque|22.915|-81.85472|0
La Gloria|Mayabeque|22.78389|-81.86972|0
La Gloria|Mayabeque|22.83838|-81.98898|0
La Granada|Mayabeque|22.73333|-82.18333|0
La Guarina|Mayabeque|22.92487|-82.29425|0
La Gía|Mayabeque|22.79033|-82.26316|0
La Herradura|Mayabeque|22.76306|-81.79417|0
La Jaula|Mayabeque|23.01214|-82.09258|0
La Julia|Mayabeque|22.9985|-82.21569|0
La Julia|Mayabeque|22.80703|-82.26312|0
La Lanza|Mayabeque|22.67071|-81.59391|0
La Leandra|Mayabeque|22.75639|-81.67583|0
La Lima|Mayabeque|22.8027|-81.67861|0
La Loma|Mayabeque|23.06667|-82.18333|0
La Loma|Mayabeque|22.85778|-81.93465|0
La Luisa|Mayabeque|23.01879|-81.86994|0
La Luisa|Mayabeque|22.72954|-82.13308|0
La Luz|Mayabeque|22.79083|-81.66139|0
La Macagua|Mayabeque|22.85238|-82.04158|0
La Madama|Mayabeque|22.82583|-81.97556|0
La Malanga|Mayabeque|22.97777|-81.7496|0
La Mariana|Mayabeque|22.81667|-82.05|0
La María|Mayabeque|22.92493|-82.22366|0
La Mesa|Mayabeque|22.97543|-82.24888|0
La Natalia|Mayabeque|22.99021|-82.14293|0
La Palma|Mayabeque|23.01667|-82.03333|0
La Palma|Mayabeque|22.88333|-82.45|0
La Paz|Mayabeque|22.81667|-82.36667|0
La Paz|Mayabeque|22.8|-82.36667|0
La Pedrera|Mayabeque|22.71011|-82.03761|0
La Pita|Mayabeque|22.96263|-82.35152|0
La Plata|Mayabeque|22.95382|-82.24199|0
La Punta|Mayabeque|22.85919|-82.25354|0
La Quinta|Mayabeque|22.83889|-82.06067|0
La Quinta|Mayabeque|22.96601|-82.18883|0
La Reglita|Mayabeque|22.72965|-81.67519|0
La Reunión|Mayabeque|22.86667|-82.2|0
La Riva|Mayabeque|22.71702|-82.08935|0
La Ruda|Mayabeque|22.84723|-82.20193|0
La Ruda|Mayabeque|22.84907|-82.20235|0
La Ruda|Mayabeque|22.71493|-81.67806|0
La Salud|Mayabeque|22.87369|-82.41989|28796
La Sepultura|Mayabeque|23.0654|-82.17787|0
La Serafina|Mayabeque|22.75521|-82.27519|0
La Sierra|Mayabeque|23.14001|-81.951|0
La Sorpresa|Mayabeque|22.98152|-82.22585|0
La Suerte|Mayabeque|22.81667|-82.38333|0
La Teresa|Mayabeque|22.81667|-82.05|0
La Unión|Mayabeque|23.02131|-82.03214|0
La Varía|Mayabeque|22.91667|-81.96667|0
La Victoria|Mayabeque|22.81675|-82.38303|0
La Viuda|Mayabeque|23.06667|-81.83333|0
Las Cabras|Mayabeque|23.08333|-82.0|0
Las Cañas Bravas|Mayabeque|23.05|-82.18333|0
Las Delicias|Mayabeque|22.85|-82.13333|0
Las Mercedes|Mayabeque|22.83333|-82.36667|0
Las Mercedes|Mayabeque|23.09784|-81.95434|0
Las Munivas|Mayabeque|23.15|-82.08333|0
Las Piedras|Mayabeque|22.78333|-81.91667|0
Las Piedras|Mayabeque|22.72291|-81.74529|0
Las Sabanas|Mayabeque|23.03333|-82.21667|0
Las Tres Marías|Mayabeque|22.76667|-82.1|0
Las Ánimas|Mayabeque|22.95|-81.9|0
Lechuga|Mayabeque|22.78298|-82.11001|0
Leones|Mayabeque|22.85|-82.43333|0
Levitán|Mayabeque|22.90135|-81.73637|0
Leyva|Mayabeque|22.96951|-82.12626|0
Liberación|Mayabeque|22.98222|-82.20489|0
Liberación|Mayabeque|22.9814|-82.20557|0
Limones|Mayabeque|22.93333|-81.78333|0
Linares|Mayabeque|22.99198|-82.19337|0
Loma Travieso|Mayabeque|23.10691|-81.94983|0
Loma de Candela|Mayabeque|22.88022|-82.06304|0
Loreto|Mayabeque|22.93333|-82.31667|0
Los Alonsos|Mayabeque|22.76256|-81.66582|0
Los Cocos|Mayabeque|23.13333|-81.91667|0
Los Cocos|Mayabeque|22.69944|-81.68825|0
Los Cuatro Hermanos|Mayabeque|22.86667|-82.43333|0
Los Egidos|Mayabeque|22.93333|-82.38333|0
Los Mameyes|Mayabeque|22.92781|-82.12884|0
Los Manguitos|Mayabeque|22.72044|-82.03694|0
Los Oficiales|Mayabeque|22.9128|-82.16454|0
Los Palos|Mayabeque|22.79413|-81.74292|0
Los Pinos|Mayabeque|22.75|-82.11667|0
Los Pinos|Mayabeque|23.03843|-81.97789|0
Los Ángeles|Mayabeque|22.75|-82.06667|0
Los Ángeles|Mayabeque|23.06163|-81.92624|0
Lotería|Mayabeque|23.05|-81.95|0
Lugo|Mayabeque|22.8|-82.36667|0
Madruga|Mayabeque|22.90977|-81.85663|33798
Malherbe|Mayabeque|22.87056|-81.84583|0
Managuaco|Mayabeque|22.91894|-82.17251|0
Mangos|Mayabeque|22.95|-81.95|0
Manrresa|Mayabeque|23.0177|-81.97012|0
Manuel Fajardo|Mayabeque|22.82821|-82.44696|0
Manuel Isla|Mayabeque|22.81148|-81.73273|0
Manuelita|Mayabeque|23.01667|-82.03333|0
Marañón|Mayabeque|22.82528|-82.20083|0
Margarita|Mayabeque|22.76583|-81.88694|0
Marques de Cárdenas|Mayabeque|22.9|-82.35|0
Marrero|Mayabeque|22.9556|-82.30062|0
Marta|Mayabeque|23.03333|-82.0|0
Marteatus|Mayabeque|22.99217|-81.78348|0
Martiattus|Mayabeque|22.83028|-81.78404|0
Martiatus|Mayabeque|22.83037|-81.78405|0
María Antonia|Mayabeque|22.93333|-81.95|0
María Lima|Mayabeque|22.9766|-82.22979|0
Massino|Mayabeque|22.78991|-82.0982|0
Matilde|Mayabeque|22.98333|-82.16667|0
Mañalich|Mayabeque|22.81112|-82.14748|0
Melena Dos|Mayabeque|22.76615|-82.13602|0
Melena del Sur|Mayabeque|22.78813|-82.15138|0
Mendoza|Mayabeque|23.03111|-82.10056|0
Menocal|Mayabeque|22.92034|-82.28804|0
Menocal|Mayabeque|22.85158|-81.95075|0
Mercedes|Mayabeque|22.89889|-81.90972|0
Miguel Marques|Mayabeque|23.01667|-82.21667|0
Mina Blanca|Mayabeque|22.94833|-82.01944|0
Minacristi|Mayabeque|22.91661|-82.03907|0
Moline|Mayabeque|22.96355|-82.29961|0
Monserrate|Mayabeque|22.99408|-82.10113|0
Montalvito|Mayabeque|22.91705|-82.21839|0
Montalvo|Mayabeque|22.8875|-82.22944|0
Monte|Mayabeque|22.75081|-82.17112|0
Montes de Oro|Mayabeque|23.03153|-81.75405|0
Morales|Mayabeque|22.94186|-82.08102|0
Moralitos|Mayabeque|22.93186|-82.07432|0
Naranjito|Mayabeque|22.86056|-81.8875|0
Naranjito|Mayabeque|22.84472|-81.90139|0
Navarra|Mayabeque|22.77333|-81.73|0
Nazareno|Mayabeque|22.93941|-82.22985|0
Nelson|Mayabeque|22.91418|-82.40592|0
Niña Sierra|Mayabeque|22.94802|-81.78102|0
Novo|Mayabeque|22.78453|-82.22512|0
Nuestra Señora de Regla|Mayabeque|22.96467|-82.13368|0
Nuestra Señora del Carmen|Mayabeque|22.98657|-82.1619|0
Nueva Industria|Mayabeque|23.0|-82.15|0
Nueva Paz|Mayabeque|22.76199|-81.75594|0
Obras Públicas|Mayabeque|22.92322|-82.10849|0
Ocaña|Mayabeque|22.83111|-81.95|0
Ojo de Agua|Mayabeque|22.91417|-81.99694|0
Ojo de Agua|Mayabeque|22.73124|-82.09415|0
Ojo de Agua|Mayabeque|22.97226|-82.17095|0
Oliva|Mayabeque|23.06667|-81.88333|0
Oliva|Mayabeque|22.98333|-82.48333|0
Oliva|Mayabeque|22.82556|-81.96583|0
Osvaldo Sánchez|Mayabeque|22.78189|-82.03403|0
Oviedo|Mayabeque|23.1|-81.9|0
O’Reilly|Mayabeque|22.81667|-82.26667|0
Pablo Noriega|Mayabeque|22.78638|-82.38724|0
Padrón|Mayabeque|22.76139|-81.97861|0
Pale|Mayabeque|22.85|-82.11667|0
Palenque|Mayabeque|22.82013|-82.0751|0
Palma de Coco|Mayabeque|23.02583|-81.68361|0
Palmarito|Mayabeque|22.88556|-81.71194|0
Panchita|Mayabeque|22.81139|-81.82083|0
Paquito Rosales|Mayabeque|22.89167|-82.45|0
Paradero|Mayabeque|22.83956|-82.34823|0
Paraíso Dos|Mayabeque|22.74057|-82.03586|0
Paraíso Uno|Mayabeque|22.82939|-82.06617|0
Pata de Vaca|Mayabeque|22.75252|-81.88831|0
Paula|Mayabeque|23.12261|-81.92067|0
Pedro Pi|Mayabeque|23.02529|-82.19032|0
Pedroso|Mayabeque|22.86857|-81.99829|0
Pedroso|Mayabeque|22.72854|-82.31104|0
Pedrín Troya|Mayabeque|22.74613|-81.92214|0
Pellejero|Mayabeque|22.74682|-82.03493|0
Penichet|Mayabeque|22.96667|-82.16667|0
Pereyade|Mayabeque|22.93333|-82.03333|0
Perjuicio|Mayabeque|22.86667|-82.08333|0
Petronila|Mayabeque|22.9|-82.08333|0
Peña del León|Mayabeque|23.04315|-81.81109|0
Pica Pica|Mayabeque|22.88333|-82.4|0
Picadura|Mayabeque|23.02739|-81.80307|0
Piedad|Mayabeque|22.70139|-81.61778|0
Piedra|Mayabeque|22.75|-82.15|0
Pilar|Mayabeque|22.74917|-81.90781|0
Pinillo|Mayabeque|22.7872|-81.97734|0
Pipián|Mayabeque|22.85607|-81.84023|0
Playa Jibacoa|Mayabeque|23.14889|-81.8501|0
Playa Mayabeque|Mayabeque|22.6739|-82.14684|0
Playa Rosario|Mayabeque|22.6674|-82.04244|0
Playa Santa Isabel|Mayabeque|22.68333|-82.18333|0
Playa del Caimito|Mayabeque|22.67953|-81.87686|0
Plazaola|Mayabeque|22.78317|-82.22134|0
Ponce|Mayabeque|23.04319|-81.83791|0
Portela|Mayabeque|23.13333|-82.01667|0
Portilla|Mayabeque|23.03333|-82.06667|0
Portilla|Mayabeque|23.0|-82.05|0
Portugalete|Mayabeque|22.98333|-82.18333|0
Porvenir|Mayabeque|22.90194|-81.91611|0
Pozo Redondo|Mayabeque|22.74903|-82.30597|0
Primavera|Mayabeque|22.74038|-81.8729|0
Primer Paso|Mayabeque|22.77429|-81.81725|0
Primero de Mayo|Mayabeque|22.73877|-82.36864|0
Providencia|Mayabeque|23.06667|-81.86667|0
Pueblo Nuevo|Mayabeque|23.15|-81.95|0
Puerto Escondido|Mayabeque|23.1391|-81.72399|0
Puerto Libre|Mayabeque|23.12304|-81.78428|0
Pulgarón|Mayabeque|22.82167|-81.82604|0
Punto Gabriel|Mayabeque|22.7975|-82.44417|0
Purial del Malherbe|Mayabeque|22.84556|-81.86056|0
Quintana|Mayabeque|22.72306|-82.30194|0
Quintero|Mayabeque|22.75111|-81.86639|0
Quivicán|Mayabeque|22.82341|-82.35563|12919
Rabo de Zorro|Mayabeque|22.75|-82.28333|0
Radames|Mayabeque|22.86667|-82.35|0
Rafael|Mayabeque|22.78333|-82.35|0
Ramírez|Mayabeque|22.75|-82.26667|0
Ravelo|Mayabeque|22.93444|-82.10194|0
Raúl Podio|Mayabeque|22.93582|-81.97038|0
Recreo|Mayabeque|22.81111|-81.92694|0
Recuerdo|Mayabeque|22.86615|-82.4611|0
Renté|Mayabeque|22.92067|-82.12746|0
Represa|Mayabeque|22.85778|-81.935|0
Rico Garrido|Mayabeque|22.98333|-81.95|0
Rissel|Mayabeque|22.78333|-82.28333|0
Rivas|Mayabeque|23.01667|-82.06667|0
Rivero|Mayabeque|22.95049|-82.1866|0
Rodeo|Mayabeque|22.76667|-82.08333|0
Rojas|Mayabeque|22.73333|-82.28333|0
Romay|Mayabeque|22.73333|-81.81667|0
Romero|Mayabeque|22.86667|-82.45|0
Rosafé|Mayabeque|22.93783|-82.12473|0
Rosalino|Mayabeque|22.93333|-82.03333|0
Rosario|Mayabeque|22.91667|-82.43333|0
Rosario|Mayabeque|22.8925|-81.98|0
Rosario|Mayabeque|22.88333|-82.0|0
Rosario|Mayabeque|22.76667|-82.43333|0
Rotolactor|Mayabeque|22.93465|-82.05707|0
Rubio|Mayabeque|22.82778|-81.98972|0
Rubén Martínez Villena|Mayabeque|22.98771|-81.83447|0
Rutz|Mayabeque|22.88333|-82.15|0
Río Blanco|Mayabeque|23.12428|-81.96914|0
Río Blanco|Mayabeque|22.88712|-82.22826|0
Río Blanco|Mayabeque|23.12503|-81.96911|0
Río Hondo|Mayabeque|22.89409|-82.27606|0
Río Hondo|Mayabeque|22.90223|-82.3106|0
Río Seco|Mayabeque|22.8083|-81.97002|0
Sabana|Mayabeque|22.8533|-82.00465|0
Sacaria|Mayabeque|22.98178|-82.14516|0
Sami|Mayabeque|22.8823|-82.33359|0
San Agustín|Mayabeque|22.81417|-81.99361|0
San Agustín|Mayabeque|22.76798|-82.37228|0
San Andrián|Mayabeque|23.08777|-81.68885|0
San Antonio|Mayabeque|22.88333|-82.4|0
San Antonio|Mayabeque|22.87722|-81.91528|0
San Antonio|Mayabeque|22.84833|-81.73639|0
San Antonio|Mayabeque|22.76667|-82.08333|0
San Antonio|Mayabeque|22.75|-82.25|0
San Antonio|Mayabeque|23.08333|-81.68333|0
San Antonio|Mayabeque|22.7614|-81.9271|0
San Antonio|Mayabeque|22.94352|-82.14933|0
San Antonio|Mayabeque|22.95222|-82.29305|0
San Antonio de Río Blanco|Mayabeque|22.88333|-82.21667|0
San Antonio de Río Blanco|Mayabeque|23.0767|-81.96251|0
San Antonio de las Vegas|Mayabeque|22.8534|-82.2602|0
San Cayetano|Mayabeque|22.73333|-82.35|0
San Cayetano|Mayabeque|22.73333|-82.11667|0
San Eduardo|Mayabeque|23.15|-81.88333|0
San Eduardo|Mayabeque|22.98417|-81.74361|0
San Esteban|Mayabeque|23.09118|-81.71665|0
San Felipe|Mayabeque|22.8197|-82.31016|0
San Francisco|Mayabeque|23.1465|-82.04411|0
San Francisco|Mayabeque|23.01667|-82.06667|0
San Francisco|Mayabeque|22.93333|-82.36667|0
San Francisco|Mayabeque|22.85|-82.23333|0
San Francisco|Mayabeque|22.83778|-81.86139|0
San Francisco|Mayabeque|22.83528|-81.83917|0
San Francisco|Mayabeque|22.78333|-82.23333|0
San Francisco|Mayabeque|22.7554|-82.16657|0
San Gabriel de Correderas|Mayabeque|23.11667|-81.98333|0
San Gregorio|Mayabeque|22.89579|-81.85572|0
San Jacinto|Mayabeque|22.93333|-82.13333|0
San José|Mayabeque|22.86779|-82.31611|0
San José|Mayabeque|23.0287|-81.8498|0
San José|Mayabeque|23.0|-82.2|0
San José|Mayabeque|22.95|-82.38333|0
San José|Mayabeque|22.90889|-81.98694|0
San José|Mayabeque|22.89917|-81.9225|0
San José|Mayabeque|22.88333|-82.38333|0
San José|Mayabeque|22.85083|-81.94056|0
San José|Mayabeque|22.81972|-81.86361|0
San José|Mayabeque|22.77455|-81.67937|0
San José|Mayabeque|22.77442|-81.98559|0
San José Rico|Mayabeque|22.73333|-82.2|0
San José de las Lajas|Mayabeque|22.96121|-82.15151|54847
San José del Tejar|Mayabeque|23.1014|-81.68358|0
San Juan|Mayabeque|23.05|-82.18333|0
San Juan|Mayabeque|22.80444|-81.93722|0
San Juan|Mayabeque|23.12253|-81.74911|0
San Juan|Mayabeque|22.87528|-82.26944|0
San Juan Nepomuceno|Mayabeque|23.05|-82.11667|0
San Julián|Mayabeque|22.88794|-81.84006|0
San Lorenzo|Mayabeque|22.80917|-81.92722|0
San Luis|Mayabeque|23.05243|-82.04267|0
San Luis|Mayabeque|22.80722|-81.86139|0
San Luis|Mayabeque|22.73361|-81.83639|0
San Manuel Polvorín|Mayabeque|22.99967|-82.19394|0
San Marcos|Mayabeque|22.95|-82.06667|0
San Mateo|Mayabeque|23.11963|-81.90397|0
San Matías|Mayabeque|23.14134|-81.9749|0
San Miguel|Mayabeque|23.05|-82.51667|0
San Miguel|Mayabeque|22.93333|-82.05|0
San Miguel|Mayabeque|22.915|-81.91889|0
San Miguel|Mayabeque|22.91528|-81.90528|0
San Miguel|Mayabeque|22.88333|-82.33333|0
San Miguel|Mayabeque|22.76667|-82.15|0
San Miguel|Mayabeque|22.71667|-82.3|0
San Miguel|Mayabeque|22.81827|-81.7669|0
San Miguel de Casanovias|Mayabeque|23.09791|-82.06891|0
San Nicolás|Mayabeque|23.06667|-82.13333|0
San Nicolás de Bari|Mayabeque|22.78444|-81.91333|14914
San Pablo|Mayabeque|22.86667|-82.35|0
San Pablo|Mayabeque|22.79972|-81.83361|0
San Pastor|Mayabeque|22.8|-82.18333|0
San Pedro|Mayabeque|23.05|-82.18333|0
San Pedro|Mayabeque|22.86472|-81.90333|0
San Pedro|Mayabeque|22.84667|-81.91056|0
San Pedro|Mayabeque|22.73333|-82.28333|0
San Pedro|Mayabeque|22.77909|-82.06221|0
San Pedro|Mayabeque|22.91972|-82.0852|0
San Rafael|Mayabeque|22.85|-82.08333|0
San Rafael|Mayabeque|22.85|-82.01667|0
San Rafael|Mayabeque|22.8225|-81.91889|0
San Rafael|Mayabeque|22.99596|-82.13283|0
San Ramón|Mayabeque|22.83111|-81.77639|0
San Ramón|Mayabeque|22.78333|-82.18333|0
San Ramón|Mayabeque|22.71667|-82.26667|0
San Salvador|Mayabeque|22.81667|-82.28333|0
San Sebastián|Mayabeque|23.05|-81.93333|0
San Vicente|Mayabeque|22.705|-82.29556|0
Sangrones|Mayabeque|22.82329|-81.76792|0
Santa Ana|Mayabeque|22.83333|-82.03333|0
Santa Ana|Mayabeque|22.95353|-82.12755|0
Santa Bárbara|Mayabeque|23.0|-81.95|0
Santa Bárbara|Mayabeque|22.9|-82.33333|0
Santa Bárbara|Mayabeque|22.74948|-82.21811|0
Santa Clara|Mayabeque|22.76369|-81.7463|0
Santa Cruz|Mayabeque|23.08361|-81.70778|0
Santa Cruz de Galindo|Mayabeque|23.08937|-81.70792|0
Santa Cruz del Norte|Mayabeque|23.15356|-81.92262|18402
Santa Elena|Mayabeque|22.91667|-82.38333|0
Santa Irene|Mayabeque|22.90547|-82.19067|0
Santa Leila|Mayabeque|23.01667|-82.05|0
Santa Lucía|Mayabeque|22.74274|-82.33424|0
Santa Marcelina|Mayabeque|23.08806|-81.71361|0
Santa Marta|Mayabeque|22.9|-82.38333|0
Santa María|Mayabeque|23.01667|-81.91667|0
Santa Mónica|Mayabeque|22.95|-82.33333|0
Santa Mónica|Mayabeque|22.85676|-82.36574|0
Santa Rita|Mayabeque|22.75|-82.26667|0
Santa Rita|Mayabeque|22.71667|-82.06667|0
Santa Rosa|Mayabeque|22.82811|-81.99534|0
Santa Rosa|Mayabeque|22.77406|-81.87746|0
Santa Rosalía|Mayabeque|22.79028|-82.34389|0
Santa Teresa|Mayabeque|22.73333|-82.26667|0
Santa Teresa|Mayabeque|22.71667|-82.1|0
Santa Teresa|Mayabeque|22.98615|-82.17731|0
Santa Águeda|Mayabeque|22.83333|-82.35|0
Santo Cristo|Mayabeque|23.03333|-82.21667|0
Santo Cristo|Mayabeque|22.88333|-82.41667|0
Santo Cristo|Mayabeque|23.04614|-82.1843|0
Santo Domingo|Mayabeque|22.85|-82.33333|0
Santo Tomás|Mayabeque|22.71306|-82.31528|0
Santo Tomás|Mayabeque|22.98551|-82.17026|0
Santovenia|Mayabeque|22.81667|-82.13333|0
Santísima Trinidad|Mayabeque|22.93333|-81.93333|0
Sastre|Mayabeque|22.82861|-81.95944|0
Sastre|Mayabeque|22.75637|-81.8407|0
Seibabo|Mayabeque|22.8732|-82.26814|0
Sere|Mayabeque|22.77861|-82.43056|0
Siboney|Mayabeque|22.96492|-82.21618|0
Sierra del Triunfo|Mayabeque|22.8375|-82.28944|0
Socorro|Mayabeque|22.96667|-81.81667|0
Socorro|Mayabeque|22.95|-81.76667|0
Soledad|Mayabeque|22.73444|-81.975|0
Somariba|Mayabeque|22.96081|-82.16328|0
Somarriba|Mayabeque|22.82538|-81.9419|0
Somorrostro|Mayabeque|22.98914|-82.18427|0
Sotolongo|Mayabeque|23.01667|-81.93333|0
Surgidero de Batabanó|Mayabeque|22.68741|-82.29381|0
Sábalo|Mayabeque|22.91667|-82.13333|0
Sábalo|Mayabeque|22.94308|-82.1384|0
Sábelo|Mayabeque|22.91667|-82.1|0
Sánchez|Mayabeque|22.94699|-82.19962|0
Taberna de Tablas|Mayabeque|23.03333|-81.96667|0
Tamarindo|Mayabeque|23.03333|-82.21667|0
Tapaste|Mayabeque|23.02433|-82.13619|0
Tasajera|Mayabeque|22.64056|-81.75389|0
Tembladera|Mayabeque|23.01667|-82.15|0
Tienda San Blas|Mayabeque|22.87194|-81.89167|0
Tienda el Volcán|Mayabeque|22.93333|-82.3|0
Tinaja|Mayabeque|22.76556|-81.95111|0
Travieso|Mayabeque|22.79096|-82.09415|0
Tridente|Mayabeque|22.79778|-81.81056|0
Trinidad|Mayabeque|22.9|-82.01667|0
Trujillo|Mayabeque|22.97596|-82.00841|0
Tumba Cuatro|Mayabeque|23.11514|-82.07544|0
Unión|Mayabeque|22.93333|-82.16667|0
Valle|Mayabeque|22.88134|-82.07078|0
Valle Elena|Mayabeque|23.03777|-81.72522|0
Valle de la Victoria|Mayabeque|23.03019|-82.17974|0
Valle del Perú|Mayabeque|22.99483|-82.07981|0
Vedado|Mayabeque|22.85|-82.03333|0
Vegas|Mayabeque|22.79059|-81.81723|0
Veintiséis de Julio|Mayabeque|22.81285|-82.36302|0
Venturilla|Mayabeque|22.8962|-81.73256|0
Viciedo|Mayabeque|23.0|-81.88333|0
Villa Emérita|Mayabeque|22.97427|-82.14364|0
Villa Jeliú|Mayabeque|22.94219|-82.21437|0
Villa Teófila|Mayabeque|22.88333|-82.06667|0
Villarreal|Mayabeque|22.84976|-82.43137|0
Villavicencio|Mayabeque|22.81778|-81.91278|0
Vista Alegre|Mayabeque|23.05418|-81.98477|0
Vista Larga|Mayabeque|23.05|-81.78333|0
Xenes|Mayabeque|22.96667|-81.81667|0
Zapote|Mayabeque|22.81667|-82.03333|0
Zapote|Mayabeque|22.74925|-82.12986|0
Zaragoza|Mayabeque|22.93292|-82.03678|0
Zayas|Mayabeque|22.74295|-82.25908|0
Zenea|Mayabeque|22.98333|-82.08333|0
Zorrilla|Mayabeque|23.01667|-81.86667|0
Álvarez|Mayabeque|22.81528|-81.88944|0
Álvarez|Mayabeque|22.8|-82.18333|0
Agua Dulce|Pinar del Río|22.78333|-83.51667|0
Aguacate|Pinar del Río|22.43333|-83.53333|0
Aguas Claras|Pinar del Río|22.22167|-83.38972|0
Aguillita|Pinar del Río|22.43333|-83.53333|0
Aida|Pinar del Río|22.33333|-83.68333|0
Ajiconal|Pinar del Río|22.46667|-83.6|0
Alexis|Pinar del Río|22.3|-83.76667|0
Alfredo Yaburt|Pinar del Río|22.52122|-83.54461|0
Algarrobo|Pinar del Río|22.35|-83.81667|0
Almacén|Pinar del Río|22.38333|-83.28333|0
Almácigos|Pinar del Río|22.38333|-83.5|0
Alonso de Rojas|Pinar del Río|22.32404|-83.42431|0
Altura del Cuyaguateje|Pinar del Río|22.15065|-84.06444|0
Alvarito Díaz|Pinar del Río|22.47245|-83.58616|0
Amelia del Retiro|Pinar del Río|22.23333|-83.76667|0
América|Pinar del Río|22.58944|-83.41472|0
Andresia|Pinar del Río|22.65|-83.25|0
Andresillo|Pinar del Río|22.11667|-84.21667|0
Angustia|Pinar del Río|22.61667|-83.28333|0
Aniceto|Pinar del Río|22.31667|-83.83333|0
Antonio Briones Montoto|Pinar del Río|22.37242|-83.55122|0
Antoñica|Pinar del Río|22.26667|-83.65|0
Antúnes|Pinar del Río|22.27013|-84.26443|0
Aracelia|Pinar del Río|22.53333|-83.6|0
Arroyo Colorado|Pinar del Río|22.76057|-83.54445|0
Arroyo Grande|Pinar del Río|22.48333|-83.58333|0
Arroyo Guano|Pinar del Río|22.44446|-83.61557|0
Arroyo Hicacos|Pinar del Río|22.46667|-83.4|0
Arroyo Hondo|Pinar del Río|22.34016|-83.83873|0
Arroyo Hondo|Pinar del Río|22.33439|-83.83847|0
Arroyo Mamacos|Pinar del Río|22.48333|-83.53333|0
Arroyo de Agua|Pinar del Río|22.57951|-83.52012|0
Arroyos de Mantua|Pinar del Río|22.3436|-84.37941|0
Asiento Viejo|Pinar del Río|22.3|-83.41667|0
Asiento Viejo|Pinar del Río|22.44416|-83.75087|0
Asiento de la Catalina|Pinar del Río|22.7|-83.41667|0
Ayerbe|Pinar del Río|22.58333|-83.5|0
Azucena|Pinar del Río|22.56667|-83.45|0
Babiney|Pinar del Río|21.97333|-84.03333|0
Babineyes|Pinar del Río|21.97383|-84.03324|0
Babineyes|Pinar del Río|21.96667|-84.01667|0
Bacunagua|Pinar del Río|22.62618|-83.195|0
Bagazar|Pinar del Río|22.18333|-84.11667|0
Baja|Pinar del Río|22.57468|-84.09482|0
Balcán|Pinar del Río|22.61382|-83.28838|0
Ballesteros|Pinar del Río|22.3|-83.75|0
Baracaldo|Pinar del Río|22.55|-83.38333|0
Barbacoa|Pinar del Río|22.3132|-83.7578|0
Barbacoa|Pinar del Río|22.30482|-83.72043|0
Bardallo|Pinar del Río|22.25|-83.85|0
Barrigona|Pinar del Río|22.23086|-83.77733|0
Baró|Pinar del Río|22.37877|-83.43179|0
Batey de Sánchez|Pinar del Río|22.41949|-83.58038|0
Bayado|Pinar del Río|22.80962|-83.51891|0
Baño de los Bermejales|Pinar del Río|22.68454|-83.4272|0
Baños de San Vicente|Pinar del Río|22.66667|-83.71667|0
Becerra Uno|Pinar del Río|22.50207|-83.55934|0
Bejuquera|Pinar del Río|22.67859|-83.81917|0
Bella María|Pinar del Río|22.73311|-83.59873|0
Benito|Pinar del Río|21.96472|-84.16056|0
Bien Parado|Pinar del Río|21.93988|-84.38665|0
Blanca Nieves|Pinar del Río|22.56667|-83.46667|0
Blanca Rosa|Pinar del Río|22.40545|-83.48057|0
Blanquizal|Pinar del Río|22.41667|-83.61667|0
Blanquizales|Pinar del Río|22.58333|-83.41667|0
Boca de Galafre|Pinar del Río|22.17909|-83.91159|0
Boca de San Diego|Pinar del Río|22.32587|-83.26975|0
Bolondrón|Pinar del Río|21.8739|-84.82556|0
Bolívar|Pinar del Río|22.12771|-84.26188|0
Boquerones|Pinar del Río|22.11667|-84.11667|0
Boquerones|Pinar del Río|22.15006|-84.10684|0
Boroallo|Pinar del Río|22.4|-83.96667|0
Brazo de Encino|Pinar del Río|22.6|-83.96667|0
Brunet|Pinar del Río|22.52613|-83.6239|0
Buena Ventura|Pinar del Río|22.29227|-83.75197|0
Buena Vista|Pinar del Río|22.58333|-83.5|0
Buena Vista|Pinar del Río|22.26667|-83.83333|0
Buena Vista|Pinar del Río|22.21667|-83.88333|0
Buenavista|Pinar del Río|22.68333|-83.23333|0
Buenavista|Pinar del Río|22.25419|-83.73703|0
Cabanzón|Pinar del Río|22.28333|-83.78333|0
Cabeza|Pinar del Río|22.47365|-83.86564|0
Cabrera|Pinar del Río|22.3|-83.8|0
Caguasales|Pinar del Río|22.61667|-83.45|0
Caiguanabo Dos|Pinar del Río|22.66908|-83.49398|0
Caiguanabo Uno|Pinar del Río|22.66661|-83.50821|0
Caimito|Pinar del Río|22.3|-84.28333|0
Caimito de Río Hondo|Pinar del Río|22.53333|-83.56667|0
Cajálbana|Pinar del Río|22.78918|-83.46861|0
Calabaza|Pinar del Río|22.65556|-83.28306|0
Calambuco|Pinar del Río|22.65|-83.36667|0
Calazán|Pinar del Río|22.21667|-84.05|0
Caliente|Pinar del Río|22.42695|-83.91863|0
Caliente|Pinar del Río|22.43962|-83.90758|0
Calixto López|Pinar del Río|22.33333|-83.78333|0
Callejón de Tranca|Pinar del Río|22.33333|-83.76667|0
Camilo Cienfuegos|Pinar del Río|22.55255|-83.37892|0
Camilo Cienfuegos|Pinar del Río|22.72329|-83.80274|0
Camino Verde|Pinar del Río|22.31734|-83.79571|0
Camino al Palmarito|Pinar del Río|22.63596|-83.70937|0
Camonte|Pinar del Río|22.56667|-83.33333|0
Campo Alegre|Pinar del Río|22.36667|-83.78333|0
Campo Alegre El Colmenar|Pinar del Río|22.18988|-83.83089|0
Campo Alegre Las Canas|Pinar del Río|22.35479|-83.77597|0
Campo Hermoso|Pinar del Río|22.25751|-83.84658|0
Cana Alta|Pinar del Río|22.42065|-83.73375|0
Canalete|Pinar del Río|22.6875|-83.58307|0
Candelaria|Pinar del Río|22.6|-83.38333|0
Cantarranas|Pinar del Río|22.26473|-83.84368|0
Cantera Sitio Peña|Pinar del Río|22.57847|-83.51946|0
Caobillas|Pinar del Río|22.21667|-83.65|0
Caobillas|Pinar del Río|22.26642|-83.51095|0
Capitán Tomás|Pinar del Río|22.59949|-83.38282|0
Capo|Pinar del Río|22.40222|-83.68722|0
Capote|Pinar del Río|22.63639|-83.28306|0
Carabelita|Pinar del Río|21.95833|-84.64167|0
Cariñosa|Pinar del Río|22.31667|-83.68333|0
Carqueja|Pinar del Río|22.80383|-83.61551|0
Carretería|Pinar del Río|22.45|-83.53333|0
Casanova|Pinar del Río|22.25|-83.73333|0
Castro|Pinar del Río|22.58333|-83.51667|0
Casualidad|Pinar del Río|22.5|-83.6|0
Catalina|Pinar del Río|22.1|-84.06667|0
Catorce a La Coloma|Pinar del Río|22.29903|-83.65004|0
Catorce a Luis Lazo|Pinar del Río|22.45465|-83.79136|0
Cayo Alto|Pinar del Río|22.55|-83.45|0
Cayo Bonito|Pinar del Río|22.21667|-84.2|0
Cayo Cana|Pinar del Río|22.41183|-83.62516|0
Cayo Ceiba|Pinar del Río|22.33333|-83.7|0
Cayo Conuco|Pinar del Río|22.27181|-83.91482|0
Cayo Conuco|Pinar del Río|22.49896|-83.65263|0
Cayo Cristóbal|Pinar del Río|22.49073|-83.5798|0
Cayo Grande|Pinar del Río|22.12546|-84.10275|0
Cayo Hueso|Pinar del Río|22.67451|-83.55121|0
Cayo Jobo|Pinar del Río|22.56667|-83.51667|0
Cayo Largo|Pinar del Río|22.41667|-83.48333|0
Cayo Piedra|Pinar del Río|22.48915|-83.59993|0
Cayo Rangel|Pinar del Río|22.56667|-83.53333|0
Cayo Revuelto|Pinar del Río|22.41667|-83.53333|0
Cayo Rodeo|Pinar del Río|22.5|-83.61667|0
Cayo del Pilar|Pinar del Río|22.31502|-83.50764|0
Cayos de San Felipe|Pinar del Río|22.54974|-83.76646|0
Cayos las Yanas|Pinar del Río|22.48333|-83.43333|0
Caño Corral|Pinar del Río|22.00657|-84.2154|0
Cañonazo|Pinar del Río|22.53333|-83.65|0
Ceiba|Pinar del Río|22.43333|-83.75|0
Ceja de Francisca|Pinar del Río|22.46601|-83.98811|0
Ceja de Guadalupe|Pinar del Río|22.31667|-83.43333|0
Ceja del Río|Pinar del Río|22.66786|-83.57825|0
Celso Maragoto|Pinar del Río|22.32|-83.66243|0
Ceniza|Pinar del Río|22.41667|-83.66667|0
Central Carmen|Pinar del Río|22.2|-83.88333|0
Centro Experimental|Pinar del Río|22.29993|-83.69428|0
Chalet de Benítez|Pinar del Río|22.51667|-83.4|0
Chamizo Uno|Pinar del Río|22.35646|-83.51556|0
Cheo López|Pinar del Río|22.31667|-83.78333|0
Chucho Fuello|Pinar del Río|22.16491|-84.04799|0
Chucho San José|Pinar del Río|22.80234|-83.57884|0
Ciego|Pinar del Río|22.25|-84.05|0
Ciego Corojo|Pinar del Río|22.1|-84.1|0
Cinco Palmas|Pinar del Río|22.48333|-83.58333|0
Clavella|Pinar del Río|22.56667|-83.45|0
Club de Caza|Pinar del Río|22.41053|-83.21821|0
Coco|Pinar del Río|22.36667|-83.7|0
Cocos|Pinar del Río|22.56667|-83.45|0
Cocos|Pinar del Río|22.15|-83.95|0
Colmenar|Pinar del Río|22.41667|-83.53333|0
Coloradas|Pinar del Río|22.46083|-83.88167|0
Colosal|Pinar del Río|22.59268|-83.39172|0
Colón|Pinar del Río|22.31667|-83.53333|0
Competencia|Pinar del Río|22.4|-83.55|0
Confederación|Pinar del Río|22.08472|-83.99694|0
Conrado Benítez|Pinar del Río|22.49123|-83.74513|0
Consolación del Sur|Pinar del Río|22.50545|-83.51309|69857
Conuco|Pinar del Río|22.36667|-83.45|0
Coníco|Pinar del Río|22.25306|-84.29333|0
Copales|Pinar del Río|22.40054|-84.29768|0
Corralito|Pinar del Río|22.66667|-83.56667|0
Corralito|Pinar del Río|22.23333|-83.95|0
Corralito Crucero|Pinar del Río|22.58919|-83.4151|0
Cortés|Pinar del Río|22.04539|-83.99905|0
Cortés|Pinar del Río|22.04586|-83.99808|0
Covadonga|Pinar del Río|21.95624|-84.0598|0
Crucero Ferro|Pinar del Río|22.66667|-83.2|0
Crucero Vidriero|Pinar del Río|22.43333|-83.56667|0
Crucero de Hecheverría|Pinar del Río|22.52351|-83.50639|0
Crucero de la Jutía|Pinar del Río|22.53333|-83.43333|0
Cuajaní|Pinar del Río|22.16667|-84.28333|0
Cuajaní|Pinar del Río|22.48333|-83.71667|0
Cuartel|Pinar del Río|22.6201|-83.71233|0
Cuatro Caminos|Pinar del Río|22.65991|-83.25699|0
Cuatro Caminos de Las Palizadas|Pinar del Río|22.25627|-83.66558|0
Cuatro Caminos del Ingenio|Pinar del Río|22.27855|-83.73697|0
Cuatro de la Coloma|Pinar del Río|22.38202|-83.68684|0
Cuba Nueva|Pinar del Río|22.39433|-83.60109|0
Cubanacan|Pinar del Río|22.57926|-83.30881|0
Cubanacán|Pinar del Río|22.46842|-83.29711|0
Cuchara|Pinar del Río|22.36667|-83.73333|0
Cuchillas de Gavilanes|Pinar del Río|22.65|-83.6|0
Cueva de la Barca|Pinar del Río|21.83033|-84.866|0
Cueva del Toro|Pinar del Río|21.95528|-84.1975|0
Curva de Vitón|Pinar del Río|22.58118|-83.46623|0
Cuyují|Pinar del Río|22.42621|-83.72783|0
César Vázquez|Pinar del Río|22.58738|-83.43856|0
Cónico|Pinar del Río|22.25306|-84.29333|0
Del Ribeiro|Pinar del Río|22.3|-83.65|0
Diecisiete a La Coloma|Pinar del Río|22.27837|-83.63333|0
Dieciséis a La Coloma|Pinar del Río|22.28387|-83.6394|0
Diez a La Coloma|Pinar del Río|22.32925|-83.66243|0
Diez a Luis Lazo|Pinar del Río|22.44846|-83.77364|0
Dimas|Pinar del Río|22.48502|-84.23636|0
Doce y Medio a La Coloma|Pinar del Río|22.31517|-83.65763|0
Dolores|Pinar del Río|22.43333|-83.65|0
Domingo Soberón|Pinar del Río|22.55|-83.4|0
Dos Hermanos|Pinar del Río|22.48333|-83.5|0
Dos Hermanos|Pinar del Río|22.21667|-83.82778|0
Dos Reyes|Pinar del Río|22.33249|-83.61164|0
Doña Elvira|Pinar del Río|22.53008|-83.51151|0
Echevarría|Pinar del Río|22.45|-83.53333|0
El Abra|Pinar del Río|22.66175|-83.48099|0
El Aguacate|Pinar del Río|22.46667|-83.46667|0
El Ají|Pinar del Río|22.18129|-84.27|0
El Almacén|Pinar del Río|22.61667|-83.7|0
El Amparo|Pinar del Río|22.23333|-83.71667|0
El Badén|Pinar del Río|22.76049|-83.72268|0
El Bagá|Pinar del Río|21.95532|-84.087|0
El Barrigonal|Pinar del Río|22.2288|-83.76911|0
El Barro|Pinar del Río|22.1|-84.11667|0
El Barón|Pinar del Río|22.28103|-83.83079|0
El Batey|Pinar del Río|22.18113|-84.21615|0
El Brazo|Pinar del Río|22.50639|-83.30583|0
El Brujo|Pinar del Río|22.35615|-83.6545|0
El Burén|Pinar del Río|22.76019|-83.4607|0
El Cabo|Pinar del Río|22.5|-83.6|0
El Cafetal|Pinar del Río|22.46667|-83.55|0
El Cafetal|Pinar del Río|22.34743|-83.78911|0
El Caguazal|Pinar del Río|22.25694|-83.92556|0
El Caimital|Pinar del Río|22.5607|-83.27218|0
El Callejón|Pinar del Río|22.37051|-83.73246|0
El Canal|Pinar del Río|22.55|-83.4|0
El Canal|Pinar del Río|22.48333|-83.38333|0
El Canal|Pinar del Río|22.59594|-83.41941|0
El Candado|Pinar del Río|22.28009|-83.70111|0
El Cangre|Pinar del Río|22.44594|-83.7716|0
El Canje|Pinar del Río|22.8|-83.51667|0
El Caribe|Pinar del Río|22.35401|-83.39652|0
El Carril|Pinar del Río|22.53333|-83.46667|0
El Carril|Pinar del Río|22.1984|-83.83086|0
El Carril|Pinar del Río|21.96279|-84.17268|0
El Cayo|Pinar del Río|22.4|-83.5|0
El Cayo|Pinar del Río|22.28333|-83.76667|0
El Cayo|Pinar del Río|22.22972|-83.77444|0
El Cayo de las Yeguas|Pinar del Río|22.58333|-83.63333|0
El Cañón|Pinar del Río|22.28333|-83.85|0
El Chico|Pinar del Río|22.55|-83.56667|0
El Chucho Vivero|Pinar del Río|22.27793|-83.80533|0
El Coco|Pinar del Río|22.28333|-83.76667|0
El Colmenar|Pinar del Río|22.41667|-83.53333|0
El Colmenar|Pinar del Río|22.31667|-84.06667|0
El Conuco|Pinar del Río|22.33333|-83.43333|0
El Conuco|Pinar del Río|22.3|-83.71667|0
El Corojal|Pinar del Río|22.36667|-83.5|0
El Corojo|Pinar del Río|22.35|-83.43333|0
El Corojo|Pinar del Río|22.25232|-83.77907|0
El Corojo|Pinar del Río|22.25198|-83.77876|0
El Corral|Pinar del Río|22.21667|-83.95|0
El Crucero del Jagüey|Pinar del Río|22.5|-83.43333|0
El Círculo|Pinar del Río|22.73373|-83.58873|0
El Dagame|Pinar del Río|22.60577|-83.45905|0
El Desempeño|Pinar del Río|22.46667|-83.45|0
El Desengaño|Pinar del Río|22.65|-83.31667|0
El Destino|Pinar del Río|22.53333|-83.58333|0
El Destino|Pinar del Río|22.28791|-83.75652|0
El Desvío|Pinar del Río|22.63333|-83.38333|0
El Desvío|Pinar del Río|22.51587|-83.69254|0
El Diecisiete|Pinar del Río|22.18032|-84.22986|0
El Divino Platón|Pinar del Río|22.28333|-83.76667|0
El Encanto|Pinar del Río|22.27565|-83.6661|0
El Encino|Pinar del Río|22.3|-83.75|0
El Fraile|Pinar del Río|21.96541|-84.43227|0
El Frijolillo|Pinar del Río|22.63333|-83.33333|0
El Gache|Pinar del Río|22.26667|-83.85|0
El Gallito|Pinar del Río|22.73811|-83.74042|0
El Gato|Pinar del Río|21.96523|-84.28975|0
El Guajirito|Pinar del Río|22.46667|-83.3|0
El Guajiro Número Uno|Pinar del Río|22.48333|-83.3|0
El Guanal|Pinar del Río|22.23949|-83.37723|0
El Guasimal|Pinar del Río|22.26667|-83.85|0
El Guayabo|Pinar del Río|22.42279|-83.79632|0
El Hatico|Pinar del Río|22.6|-83.51667|0
El Hatillo|Pinar del Río|22.28333|-83.75|0
El Hato|Pinar del Río|22.65|-83.36667|0
El Hato|Pinar del Río|22.5|-83.51667|0
El Hato|Pinar del Río|22.26667|-83.76667|0
El Hato|Pinar del Río|22.2|-84.21667|0
El Hondón|Pinar del Río|22.1|-84.0|0
El Indio|Pinar del Río|22.68333|-83.38333|0
El Inglés|Pinar del Río|22.25472|-83.6225|0
El Inglés|Pinar del Río|22.38728|-83.71975|0
El Jacinto|Pinar del Río|22.23333|-83.76667|0
El Jobo|Pinar del Río|22.53283|-83.98055|0
El Jíbaro|Pinar del Río|22.46833|-83.63389|0
El Jíbaro|Pinar del Río|22.24368|-83.86645|0
El Limón|Pinar del Río|21.94196|-84.03378|0
El Lote|Pinar del Río|22.55777|-83.55373|0
El Macío|Pinar del Río|22.24552|-83.73776|0
El Maduro|Pinar del Río|22.56667|-83.48333|0
El Majagua|Pinar del Río|22.37819|-83.80416|0
El Mamey|Pinar del Río|22.35|-83.7|0
El Mamey|Pinar del Río|22.44071|-83.75544|0
El Manajú|Pinar del Río|22.21667|-83.75|0
El Mandadero|Pinar del Río|22.24306|-83.84611|0
El Mango|Pinar del Río|22.51667|-83.45|0
El Mango|Pinar del Río|22.26667|-83.83333|0
El Marañón|Pinar del Río|22.36667|-83.75|0
El Marañón|Pinar del Río|22.33342|-84.37021|0
El Martillo|Pinar del Río|22.18333|-83.91667|0
El Micons|Pinar del Río|22.6832|-83.5325|0
El Mirador|Pinar del Río|22.34927|-83.76514|0
El Moncada|Pinar del Río|22.5471|-83.83866|0
El Mulo|Pinar del Río|22.45711|-83.89017|0
El Ocuje|Pinar del Río|22.53852|-83.48873|0
El Palmar|Pinar del Río|22.22305|-83.64609|0
El Palmarito|Pinar del Río|22.65|-83.73333|0
El Paraíso|Pinar del Río|22.58333|-83.31667|0
El Paraíso|Pinar del Río|22.46667|-83.45|0
El Paraíso|Pinar del Río|22.3|-83.75|0
El Paso|Pinar del Río|22.51667|-83.45|0
El Peñón|Pinar del Río|22.6|-83.33333|0
El Pilar|Pinar del Río|22.46667|-83.45|0
El Pinar|Pinar del Río|22.3|-83.78333|0
El Pinar|Pinar del Río|22.41304|-83.47995|0
El Pino|Pinar del Río|22.39454|-84.28045|0
El Pitirre|Pinar del Río|22.34833|-83.78861|0
El Pitirre|Pinar del Río|22.67318|-83.25927|0
El Porvenir|Pinar del Río|22.34808|-83.77444|0
El Porvenir|Pinar del Río|22.35|-83.75|0
El Potrerito|Pinar del Río|22.33333|-83.83333|0
El Potrero de los Bueyes|Pinar del Río|22.22611|-83.65083|0
El Progreso|Pinar del Río|22.38333|-83.53333|0
El Punto|Pinar del Río|22.60947|-83.85708|0
El Rancho|Pinar del Río|22.4|-83.78333|0
El Realengo|Pinar del Río|22.24493|-83.82221|0
El Regalo|Pinar del Río|22.22413|-84.0518|0
El Resolladero|Pinar del Río|22.43333|-83.93333|0
El Retiro|Pinar del Río|22.24672|-83.76914|0
El Retiro|Pinar del Río|22.23333|-83.78333|0
El Retiro|Pinar del Río|22.15|-83.95|0
El Retiro|Pinar del Río|21.92847|-84.17438|0
El Roblar Dos|Pinar del Río|22.30125|-83.41724|0
El Roblar Uno|Pinar del Río|22.30555|-83.41909|0
El Rosario|Pinar del Río|22.43333|-83.53333|0""",
        """El Rosario|Pinar del Río|22.2289|-83.82914|0
El Rosario|Pinar del Río|22.7671|-83.69661|0
El Rosario|Pinar del Río|21.97716|-84.0422|0
El Sabino|Pinar del Río|22.55|-83.28333|0
El Salado|Pinar del Río|22.27998|-83.52718|0
El Salvador|Pinar del Río|22.26141|-83.81409|0
El Sitio|Pinar del Río|22.73739|-83.51227|0
El Sitio|Pinar del Río|22.59161|-83.79186|0
El Sitio|Pinar del Río|22.3301|-83.61987|0
El Solistral|Pinar del Río|22.18333|-83.93333|0
El Tabaco|Pinar del Río|22.28333|-83.81667|0
El Tejar|Pinar del Río|22.45709|-83.62292|0
El Tejar|Pinar del Río|22.58333|-83.26667|0
El Tejar|Pinar del Río|22.27861|-83.73528|0
El Tejar|Pinar del Río|22.31593|-83.4266|0
El Tomeguín|Pinar del Río|22.77267|-83.70847|0
El Tomás|Pinar del Río|22.42455|-83.52628|0
El Toro|Pinar del Río|22.41667|-83.58333|0
El Trampolín|Pinar del Río|22.65761|-83.66022|0
El Tumbadero|Pinar del Río|22.61667|-83.7|0
El Valle|Pinar del Río|22.17762|-84.02072|0
El Valle|Pinar del Río|22.11667|-84.06667|0
El Vallecito|Pinar del Río|21.94459|-84.32987|0
El Venero|Pinar del Río|22.67722|-83.92444|0
El Veral|Pinar del Río|21.9465|-84.53034|0
El Vizcaíno|Pinar del Río|22.37911|-83.73035|0
El Yale|Pinar del Río|22.31|-83.75194|0
El Yayal|Pinar del Río|22.24933|-83.97624|0
El Yayal|Pinar del Río|22.67349|-83.65109|0
Elena|Pinar del Río|22.44442|-83.66652|0
Emilio Amador|Pinar del Río|22.3226|-83.79713|0
Encarnación del Cristo|Pinar del Río|22.60286|-83.30805|0
Encina|Pinar del Río|22.41667|-83.53333|0
Encinal Alto|Pinar del Río|22.68889|-83.68111|0
Enrique Troncoso|Pinar del Río|22.35445|-83.65483|0
Ensenada de las Casas|Pinar del Río|22.65|-83.75|0
Entrada Dos Ríos|Pinar del Río|22.44187|-83.50132|0
Entronque Ancón|Pinar del Río|22.6824|-83.70755|0
Entronque Bailén|Pinar del Río|22.17861|-83.9568|0
Entronque El Rosario|Pinar del Río|22.75731|-83.73229|0
Entronque La Palma Dos|Pinar del Río|22.69343|-83.70128|0
Entronque La Palma Uno|Pinar del Río|22.69182|-83.70402|0
Entronque Las Catalinas|Pinar del Río|22.14724|-84.07931|0
Entronque al Central|Pinar del Río|22.80307|-83.51637|0
Entronque de Cayo Largo|Pinar del Río|22.40946|-84.27825|0
Entronque de Forteza|Pinar del Río|22.29544|-83.80701|0
Entronque de Herradura|Pinar del Río|22.57462|-83.45539|0
Entronque de Luengo|Pinar del Río|22.29845|-83.67582|0
Entronque de Ovas|Pinar del Río|22.47002|-83.63603|0
Entronque de Pilotos|Pinar del Río|22.49093|-83.59634|0
Entronque de San Diego|Pinar del Río|22.61033|-83.31213|0
Entronque de San Luis|Pinar del Río|22.33913|-83.78949|0
Entronque de los Palacios|Pinar del Río|22.63078|-83.26255|0
Entronque del Guayabo|Pinar del Río|22.44203|-83.76014|0
Escoba Rubia|Pinar del Río|22.43333|-83.66667|0
Espanta Sueño|Pinar del Río|22.26717|-83.70196|0
Espanta Sueños|Pinar del Río|22.28333|-83.68333|0
Esperanza|Pinar del Río|22.51667|-83.46667|0
Esperanza|Pinar del Río|22.31667|-83.85|0
Espolón|Pinar del Río|22.48333|-83.55|0
Esponja|Pinar del Río|22.53333|-83.63333|0
Estefanía|Pinar del Río|22.65|-83.58333|0
Estratagema|Pinar del Río|22.64851|-83.22804|0
Fajardo|Pinar del Río|22.18333|-84.11667|0
Filomena|Pinar del Río|22.23333|-83.83333|0
Finca Nueva|Pinar del Río|22.11895|-84.18094|0
Flor de Cayajabo|Pinar del Río|22.5|-83.61667|0
Flor de Cuba|Pinar del Río|22.37323|-83.73202|0
Florentina|Pinar del Río|22.53333|-83.4|0
Flores|Pinar del Río|22.86667|-83.35|0
Foello|Pinar del Río|22.14694|-84.0375|0
Fonte|Pinar del Río|22.65|-83.55|0
Forteza|Pinar del Río|22.28903|-83.79683|0
Fortuna|Pinar del Río|22.30236|-83.79701|0
Fábrica|Pinar del Río|22.85|-83.36667|0
Galafre Nuevo|Pinar del Río|22.21214|-83.89224|0
Galafre Viejo|Pinar del Río|22.22364|-83.88094|0
Galalón|Pinar del Río|22.6866|-83.46929|0
Gallega|Pinar del Río|22.45|-83.65|0
Galope|Pinar del Río|22.21864|-83.84921|0
Gausas|Pinar del Río|22.23333|-84.05|0
Gener|Pinar del Río|21.94592|-84.16456|0
Gramales|Pinar del Río|22.51667|-83.96667|0
Gramales|Pinar del Río|22.49152|-83.95664|0
Granja Avícola|Pinar del Río|22.15599|-84.04479|0
Granma|Pinar del Río|22.54065|-83.86075|0
Guacamaya|Pinar del Río|22.72301|-83.57101|0
Guacamaya|Pinar del Río|22.64726|-83.23636|0
Guachinanga|Pinar del Río|22.6|-83.33333|0
Guainacabo|Pinar del Río|22.31674|-83.79102|0
Guainacabo|Pinar del Río|22.32575|-83.78066|0
Guajiro Número Dos|Pinar del Río|22.48333|-83.3|0
Guanchero|Pinar del Río|22.56667|-83.53333|0
Guane|Pinar del Río|22.20397|-84.0885|16548
Guanito|Pinar del Río|22.47559|-83.81138|0
Guanitos|Pinar del Río|22.65|-83.66667|0
Guasimal|Pinar del Río|22.43333|-83.16667|0
Guatana|Pinar del Río|22.33778|-83.66028|0
Guayabito|Pinar del Río|22.18333|-83.93333|0
Gubieda|Pinar del Río|22.35318|-83.6659|0
Guillén|Pinar del Río|22.17361|-83.89944|0
Guillén|Pinar del Río|22.18486|-83.93967|0
Güira|Pinar del Río|22.21667|-83.83333|0
Hacienda Camarones|Pinar del Río|22.40667|-84.26194|0
Hacienda San Bolondrón|Pinar del Río|21.88333|-84.83333|0
Hato Amado|Pinar del Río|22.5|-83.46667|0
Hato Guane|Pinar del Río|22.18208|-84.26476|0
Hato Viejo|Pinar del Río|22.17306|-84.23889|0
Hato de Quemado Grande|Pinar del Río|22.43333|-83.45|0
Hato de la Cruz|Pinar del Río|22.51667|-83.63333|0
Hechavarría|Pinar del Río|22.65|-83.21667|0
Hechavarría|Pinar del Río|22.63333|-83.21667|0
Hermanos Saíz|Pinar del Río|22.26372|-83.80518|0
Hermanos Vena|Pinar del Río|22.34218|-83.7774|0
Herradura|Pinar del Río|22.51617|-83.41485|0
Herradura|Pinar del Río|22.47934|-83.43443|0
Herradura|Pinar del Río|22.51217|-83.41365|0
Higuera|Pinar del Río|22.26667|-83.83333|0
Hogar del Anciano|Pinar del Río|22.44028|-83.695|0
Hogar del Niño|Pinar del Río|22.4425|-83.68444|0
Hondanada|Pinar del Río|22.6|-83.48333|0
Hondones|Pinar del Río|22.3175|-83.80333|0
Hoyo Colorado|Pinar del Río|22.47389|-83.94868|0
Hoyo La Mar|Pinar del Río|22.5678|-83.56751|0
Hoyo Limones|Pinar del Río|22.73333|-83.5|0
Hoyo de Mena|Pinar del Río|22.3|-83.8|0
Hoyo de Monterrey|Pinar del Río|22.28333|-83.83333|0
Hoyo de Villa Franca|Pinar del Río|22.28333|-83.81667|0
Hoyo del Gato|Pinar del Río|22.6|-83.51667|0
Humara|Pinar del Río|22.35|-83.7|0
Humaran|Pinar del Río|22.35886|-83.71013|0
Iglesias|Pinar del Río|22.46667|-83.41667|0
Incinal Las Taironas|Pinar del Río|22.44219|-83.70982|0
Inclán|Pinar del Río|22.64317|-83.25402|0
Inocencia|Pinar del Río|22.18333|-83.91667|0
Irenes|Pinar del Río|21.975|-84.21833|0
Isabel Díaz|Pinar del Río|22.15|-83.95|0
Isabel María|Pinar del Río|22.48662|-83.8399|0
Isabel María|Pinar del Río|22.4755|-83.81061|0
Isabel Rubio|Pinar del Río|22.16455|-84.0978|0
Isidro Barredo|Pinar del Río|22.4934|-83.66619|0
Isleña|Pinar del Río|22.5|-83.56667|0
Itabo Grande|Pinar del Río|22.4|-83.53333|0
Jagua Macho|Pinar del Río|22.58333|-83.28333|0
Jagüey Grande|Pinar del Río|22.33267|-83.79723|0
Jara|Pinar del Río|22.45801|-83.7008|0
Jocuma|Pinar del Río|22.4|-83.6|0
Jone|Pinar del Río|22.5|-83.23333|0
Jovero Nuevo|Pinar del Río|22.07045|-84.16344|0
Jovero Viejo|Pinar del Río|22.05821|-84.17161|0
Juan Acosta|Pinar del Río|22.39583|-83.43583|0
Juan Gómez|Pinar del Río|22.20317|-84.15832|0
Juan Martín|Pinar del Río|22.34134|-83.41991|0
Juan Pérez|Pinar del Río|22.55905|-83.47257|0
Juan de Hería|Pinar del Río|22.28333|-83.85|0
Julio A. Mella|Pinar del Río|22.22609|-83.71317|0
Julio Antonio Mella|Pinar del Río|22.60648|-83.92347|0
Julio Antonio Mella|Pinar del Río|22.31428|-83.66284|0
Julián Alemán|Pinar del Río|22.45056|-83.50298|0
Junta Macurijes|Pinar del Río|22.35426|-83.79383|0
Junta Número Dos|Pinar del Río|22.3|-83.78333|0
Junta Número Uno|Pinar del Río|22.3|-83.78333|0
La Abonera|Pinar del Río|22.21233|-84.0805|0
La Aguada|Pinar del Río|22.5|-83.51667|0
La Aida|Pinar del Río|22.26272|-83.81627|0
La Albertar|Pinar del Río|22.31667|-83.76667|0
La Almendra|Pinar del Río|22.5|-83.51667|0
La Amelia|Pinar del Río|22.51667|-83.5|0
La Americana|Pinar del Río|22.58333|-83.28333|0
La Amistad|Pinar del Río|22.2982|-83.41752|0
La Andreíta|Pinar del Río|22.34889|-83.75389|0
La Angelita|Pinar del Río|22.3|-83.65|0
La Anita|Pinar del Río|22.8147|-83.50241|0
La Antigua|Pinar del Río|22.16667|-84.08333|0
La Apetecida|Pinar del Río|22.32376|-83.65878|0
La Arboleda|Pinar del Río|22.33333|-83.76667|0
La Asunción|Pinar del Río|22.56667|-83.3|0
La Asunción|Pinar del Río|22.3|-83.66667|0
La Aurora|Pinar del Río|22.28333|-83.75|0
La Bajada|Pinar del Río|21.92167|-84.48431|0
La Barbarita Dos|Pinar del Río|22.5195|-83.30792|0
La Barbarita Uno|Pinar del Río|22.52938|-83.34571|0
La Baría|Pinar del Río|22.72368|-83.5355|0
La Bayoneta|Pinar del Río|22.45|-83.58333|0
La Bermeja|Pinar del Río|22.46324|-83.57041|0
La Bertha|Pinar del Río|22.31065|-83.77408|0
La Cabaña|Pinar del Río|22.43331|-83.70519|0
La Caimana|Pinar del Río|22.22833|-83.70444|0
La Campana|Pinar del Río|22.63333|-83.26667|0
La Campana|Pinar del Río|22.55|-83.33333|0
La Campana|Pinar del Río|22.33778|-83.75056|0
La Campana|Pinar del Río|22.40105|-83.58573|0
La Candelaria|Pinar del Río|22.28333|-83.66667|0
La Candita|Pinar del Río|22.23333|-83.83333|0
La Cantera|Pinar del Río|22.3624|-83.97721|0
La Cantera|Pinar del Río|22.58656|-83.52449|0
La Caoba|Pinar del Río|22.35|-83.81667|0
La Caridad|Pinar del Río|22.56667|-83.51667|0
La Carlota|Pinar del Río|22.28333|-83.66667|0
La Carlota|Pinar del Río|22.23482|-83.86319|0
La Carolina|Pinar del Río|22.23333|-83.76667|0
La Casita|Pinar del Río|22.25|-83.86667|0
La Casualidad|Pinar del Río|22.4|-83.53333|0
La Catalina|Pinar del Río|22.18333|-83.93333|0
La Ceiba|Pinar del Río|22.6|-83.65|0
La Ceiba|Pinar del Río|22.56667|-83.53333|0
La Ceiba|Pinar del Río|22.48778|-83.48583|0
La Ceiba|Pinar del Río|22.36583|-83.75306|0
La Ceiba|Pinar del Río|22.26667|-83.81667|0
La Ceiba|Pinar del Río|22.26667|-83.78333|0
La Ceiba|Pinar del Río|22.18|-84.31444|0
La Ceiba|Pinar del Río|22.16667|-83.95|0
La Ceiba|Pinar del Río|22.23705|-83.83052|0
La Ceja|Pinar del Río|22.77346|-83.54432|0
La Ceja|Pinar del Río|22.42996|-84.23434|0
La Cejita|Pinar del Río|22.53333|-83.6|0
La Central|Pinar del Río|22.5|-83.56667|0
La Chicharra|Pinar del Río|22.29748|-83.7803|0
La Ciruela|Pinar del Río|22.32541|-83.83906|0
La Coloma|Pinar del Río|22.24268|-83.57385|0
La Colonia|Pinar del Río|22.07339|-84.00905|0
La Colorada|Pinar del Río|22.76028|-83.58944|0
La Comuna|Pinar del Río|22.24798|-83.84994|0
La Comunidad|Pinar del Río|22.42723|-83.46132|0
La Concepción|Pinar del Río|22.66|-83.54333|0
La Conchita|Pinar del Río|22.16667|-83.91667|0
La Conchita|Pinar del Río|22.04131|-84.01392|0
La Corona|Pinar del Río|22.31667|-83.76667|0
La Costanera|Pinar del Río|22.68931|-83.72764|0
La Cruz|Pinar del Río|22.5683|-83.51138|0
La Cruz|Pinar del Río|22.28333|-83.76667|0
La Cuadra|Pinar del Río|22.58971|-83.72738|0
La Cubana|Pinar del Río|22.51048|-83.2184|0
La Curva|Pinar del Río|22.23552|-84.0459|0
La Curva del Tarro|Pinar del Río|22.64079|-83.71126|0
La Dolores|Pinar del Río|22.33333|-83.75|0
La Dolorita|Pinar del Río|22.13333|-84.06667|0
La Eloísa|Pinar del Río|22.25|-83.83333|0
La Envidia|Pinar del Río|22.41885|-83.78514|0
La Esmeralda|Pinar del Río|22.63333|-83.7|0
La Esmeralda|Pinar del Río|22.53899|-83.51088|0
La Española|Pinar del Río|22.53333|-83.48333|0
La Esperanza|Pinar del Río|22.58333|-83.31667|0
La Esperanza|Pinar del Río|22.50342|-83.54409|0
La Esperanza|Pinar del Río|22.46667|-83.56667|0
La Esperanza|Pinar del Río|22.32083|-83.42056|0
La Esperanza|Pinar del Río|22.23333|-83.76667|0
La Esperanza|Pinar del Río|22.29041|-83.77684|0
La Estela|Pinar del Río|22.56667|-83.45|0
La Estrella|Pinar del Río|22.48333|-83.41667|0
La Eulalia|Pinar del Río|22.48333|-83.3|0
La Fe|Pinar del Río|22.31667|-83.75|0
La Fe|Pinar del Río|22.04042|-84.27099|0
La Feita|Pinar del Río|22.59306|-83.72639|0
La Fortuna|Pinar del Río|22.31667|-83.41667|0
La Furnia|Pinar del Río|21.91758|-84.04791|0
La Gallina|Pinar del Río|22.16667|-84.05|0
La Gloria|Pinar del Río|22.43333|-83.56667|0
La Goleta|Pinar del Río|22.53333|-83.55|0
La Granada|Pinar del Río|22.46667|-83.56667|0
La Grifa|Pinar del Río|22.01175|-84.02507|0
La Guabina|Pinar del Río|22.4661|-83.7533|0
La Guanajera|Pinar del Río|22.50638|-83.553|0
La Guapa|Pinar del Río|22.28934|-83.65426|0
La Guardia|Pinar del Río|22.25|-83.85|0
La Guasaza|Pinar del Río|22.64551|-83.71398|0
La Guásima|Pinar del Río|22.48333|-83.6|0
La Güira|Pinar del Río|22.55|-83.41667|0
La Güira|Pinar del Río|22.63051|-83.40658|0
La Güira|Pinar del Río|22.58333|-83.31667|0
La Güira|Pinar del Río|21.96339|-84.18925|0
La India|Pinar del Río|22.48333|-83.6|0
La India|Pinar del Río|22.55424|-83.47759|0
La Inocencia|Pinar del Río|22.18333|-83.95|0
La Isabel|Pinar del Río|22.28333|-83.75|0
La Isabel|Pinar del Río|22.26186|-83.66577|0
La Isaura|Pinar del Río|22.26667|-83.78333|0
La Isla|Pinar del Río|22.28333|-83.73333|0
La Isleta|Pinar del Río|22.62073|-83.32829|0
La Isleña|Pinar del Río|22.51667|-83.58333|0
La Jagua|Pinar del Río|22.5|-83.56667|0
La Jagua|Pinar del Río|22.48333|-83.58333|0
La Jagua|Pinar del Río|22.1|-84.08333|0
La Jagua|Pinar del Río|22.41667|-84.13333|0
La Jagua|Pinar del Río|22.73032|-83.63065|0
La Jagua Vieja|Pinar del Río|22.71667|-83.61667|0
La Jarrata|Pinar del Río|21.97222|-84.26667|0
La Jaula|Pinar del Río|21.96018|-84.41145|0
La Jocuma|Pinar del Río|22.35|-83.45|0
La Josefina|Pinar del Río|22.56667|-83.3|0
La Josefina|Pinar del Río|22.51667|-83.5|0
La Josefita|Pinar del Río|22.18333|-83.9|0
La Julia|Pinar del Río|22.50417|-83.53806|0
La Julia|Pinar del Río|22.31667|-83.65|0
La Julia|Pinar del Río|22.2|-83.91667|0
La Junta|Pinar del Río|22.30485|-83.7773|0
La Jíbara|Pinar del Río|22.73333|-83.55|0
La Jíquima|Pinar del Río|22.53333|-83.58333|0
La Jíquima|Pinar del Río|22.41667|-83.25|0
La Jócuma|Pinar del Río|22.40906|-83.38087|0
La Legua|Pinar del Río|22.6|-83.45|0
La Leña|Pinar del Río|22.58062|-83.57106|0
La Libertad|Pinar del Río|22.51667|-83.43333|0
La Lima|Pinar del Río|22.56667|-83.41667|0
La Lima|Pinar del Río|22.18333|-84.08333|0
La Lima|Pinar del Río|22.44548|-83.64487|0
La Llave|Pinar del Río|22.73333|-83.61667|0
La Loma|Pinar del Río|22.17611|-84.11111|0
La Lucha|Pinar del Río|22.56667|-83.46667|0
La Luisa|Pinar del Río|22.63333|-83.28333|0
La Luisa|Pinar del Río|22.30942|-83.79671|0
La Luisa|Pinar del Río|22.23333|-83.76667|0
La Macorina|Pinar del Río|22.51669|-83.62399|0
La Majagua|Pinar del Río|22.73333|-83.58333|0
La Majagua|Pinar del Río|22.43333|-83.53333|0
La Majagua|Pinar del Río|22.36694|-83.95806|0
La Majagua|Pinar del Río|22.28333|-83.76667|0
La Majagua|Pinar del Río|22.23333|-83.71667|0
La Majagua|Pinar del Río|22.01667|-84.01667|0
La Malagueta|Pinar del Río|22.33333|-83.8|0
La Manigua|Pinar del Río|22.2193|-84.33274|0
La Manila|Pinar del Río|22.25|-83.68333|0
La Manuela|Pinar del Río|22.28333|-83.81667|0
La María|Pinar del Río|22.53333|-83.48333|0
La María|Pinar del Río|22.33333|-83.8|0
La María|Pinar del Río|22.29194|-83.6475|0
La María|Pinar del Río|22.25|-83.78333|0
La María|Pinar del Río|22.23333|-83.76667|0
La Mati de Barbacoas|Pinar del Río|22.31667|-83.73333|0
La Matilde|Pinar del Río|22.33333|-83.75|0
La Matilde|Pinar del Río|22.3|-83.76667|0
La Matilde|Pinar del Río|22.28333|-83.75|0
La Mejorana|Pinar del Río|22.33333|-83.45|0
La Metuca|Pinar del Río|22.48333|-83.58333|0
La Montañesa|Pinar del Río|22.26667|-83.83333|0
La Mulata|Pinar del Río|22.63333|-83.38333|0
La Mulata|Pinar del Río|22.34604|-83.77446|0
La Mulata|Pinar del Río|22.85718|-83.38205|0
La Máquina|Pinar del Río|22.3|-83.73333|0
La Máquina|Pinar del Río|22.29583|-83.73222|0
La Nelsa|Pinar del Río|22.28167|-83.68111|0
La Niña|Pinar del Río|22.63333|-83.38333|0
La Nueva Majagua|Pinar del Río|22.33333|-83.96667|0
La Obdulia|Pinar del Río|22.63333|-83.2|0
La Occidental|Pinar del Río|22.3|-83.75|0
La Oliva|Pinar del Río|22.38521|-84.30263|0
La Oprimada|Pinar del Río|22.33333|-83.8|0
La Paila|Pinar del Río|22.51667|-83.58333|0
La Palma|Pinar del Río|22.74819|-83.55477|0
La Paloma|Pinar del Río|22.21667|-83.8|0
La Panchita|Pinar del Río|22.3|-83.73333|0
La Panchita|Pinar del Río|22.32949|-83.47513|0
La Pastora|Pinar del Río|22.52564|-83.63975|0
La Pastora|Pinar del Río|22.59897|-83.36984|0
La Paz|Pinar del Río|22.85|-83.4|0
La Paz|Pinar del Río|22.36661|-83.68452|0
La Pedrera|Pinar del Río|22.33333|-83.75|0
La Pedrera|Pinar del Río|22.28333|-83.83333|0
La Pelada|Pinar del Río|22.51667|-83.58333|0
La Perdida|Pinar del Río|22.58333|-83.48333|0
La Piedra|Pinar del Río|22.42824|-83.76104|0
La Piedra|Pinar del Río|22.24332|-83.86107|0
La Pimienta|Pinar del Río|22.5|-83.9|0
La Pimienta|Pinar del Río|22.56943|-83.88993|0
La Pollita|Pinar del Río|22.51667|-83.58333|0
La Primavera|Pinar del Río|22.35|-83.73333|0
La Primera Vigía|Pinar del Río|22.63333|-83.35|0
La Punta de la Llana|Pinar del Río|22.31667|-83.35|0
La Quinta|Pinar del Río|22.48034|-83.68289|0
La Ramona|Pinar del Río|22.33056|-83.46306|0
La Redonda|Pinar del Río|22.46667|-83.51667|0
La República|Pinar del Río|22.3|-83.41667|0
La República|Pinar del Río|22.48372|-83.60698|0
La Rosa|Pinar del Río|22.52207|-83.30507|0
La Rosa|Pinar del Río|22.29733|-83.49912|0
La Rosa|Pinar del Río|22.37628|-83.69956|0
La Rosalía|Pinar del Río|22.48333|-83.31667|0
La Sabana|Pinar del Río|22.65|-83.95|0
La Sabana|Pinar del Río|22.3|-83.73333|0
La Semilla|Pinar del Río|22.36667|-83.46667|0
La Serafina|Pinar del Río|22.86667|-83.4|0
La Serafina|Pinar del Río|22.26667|-83.78333|0
La Sierra|Pinar del Río|21.88333|-84.83333|0
La Sofía|Pinar del Río|22.41667|-83.58333|0
La Soledad|Pinar del Río|22.31444|-83.68778|0
La Solita|Pinar del Río|22.39332|-83.71532|0
La Suerte|Pinar del Río|22.26025|-83.82514|0
La Tea|Pinar del Río|22.21741|-83.82967|0
La Tea|Pinar del Río|22.21667|-83.83333|0
La Tomasita|Pinar del Río|22.56384|-83.44124|0
La Tortuga|Pinar del Río|22.31579|-83.42349|0
La Tranquilidad|Pinar del Río|22.31667|-83.85|0
La Tumba|Pinar del Río|22.55|-83.61667|0
La Tuna|Pinar del Río|22.38333|-83.55|0
La Unión|Pinar del Río|22.86667|-83.4|0
La Unión|Pinar del Río|22.31667|-83.75|0
La Unión|Pinar del Río|22.28333|-83.73333|0
La Unión|Pinar del Río|22.28491|-83.49431|0
La Valla|Pinar del Río|22.32731|-83.79699|0
La Vega|Pinar del Río|22.30117|-83.48855|0
La Veguita|Pinar del Río|22.56667|-83.31667|0
La Veinticuatro|Pinar del Río|22.84814|-83.43545|0
La Veterana|Pinar del Río|22.52333|-83.50694|0
La Victoria|Pinar del Río|22.26582|-83.79086|0
La Vieja|Pinar del Río|22.23611|-84.03056|0
La Vigueta|Pinar del Río|22.53333|-83.58333|0
La Vigía|Pinar del Río|22.30666|-84.373|0
La Vigía|Pinar del Río|22.32583|-84.34389|0
La Vigía|Pinar del Río|22.64177|-83.33984|0
La Virginia|Pinar del Río|22.2729|-83.79845|0
La Yaba|Pinar del Río|22.51667|-83.58333|0
La Yana|Pinar del Río|21.9546|-83.99609|0
La Yaya|Pinar del Río|22.33333|-83.76667|0
La Yaya|Pinar del Río|22.26667|-83.86667|0
Lacona|Pinar del Río|22.23333|-84.05|0
Laguna Santa Lucía|Pinar del Río|22.17544|-84.3284|0
Laguna Vieja|Pinar del Río|22.1365|-84.02008|0
Laguna de Santa María|Pinar del Río|22.3|-83.71667|0
Lagunillas|Pinar del Río|22.33484|-83.83851|0
Lagunita|Pinar del Río|22.47408|-83.62508|0
Lajas|Pinar del Río|22.58333|-83.46667|0
Landa|Pinar del Río|22.5|-83.13333|0
Las Balizas|Pinar del Río|22.72817|-83.6386|0
Las Cadenas|Pinar del Río|22.8572|-83.42079|0
Las Cajas|Pinar del Río|21.95018|-84.2757|0
Las Calabacillas|Pinar del Río|22.21444|-83.89|0
Las Canas|Pinar del Río|22.38333|-83.53333|0
Las Canas|Pinar del Río|22.08333|-84.05|0
Las Canas|Pinar del Río|22.21829|-83.59358|0
Las Carabelas|Pinar del Río|22.65173|-83.218|0
Las Carboneras|Pinar del Río|22.63318|-83.44746|0
Las Cañas|Pinar del Río|22.48333|-83.61667|0
Las Cañas|Pinar del Río|22.36667|-84.23333|0
Las Cañas|Pinar del Río|22.21333|-84.10972|0
Las Chuchillas de Milián|Pinar del Río|22.31667|-83.71667|0
Las Clavellinas|Pinar del Río|22.23944|-84.36556|0
Las Cruces|Pinar del Río|22.28333|-83.43333|0
Las Cruces|Pinar del Río|22.25648|-83.78574|0
Las Cruces|Pinar del Río|22.21639|-84.13972|0
Las Cruces|Pinar del Río|22.4404|-83.75008|0
Las Cruces de Avalo|Pinar del Río|22.18333|-84.31667|0
Las Cumbres|Pinar del Río|22.23333|-83.9|0
Las Delicias|Pinar del Río|22.61544|-83.72149|0
Las Delicias|Pinar del Río|22.38333|-83.5|0
Las Delicias|Pinar del Río|22.36667|-83.46667|0
Las Delicias|Pinar del Río|22.28333|-83.85|0
Las Delicias|Pinar del Río|22.23333|-83.78333|0
Las Dolores|Pinar del Río|22.31667|-83.76667|0
Las Dos Isabel|Pinar del Río|22.26667|-83.85|0
Las Guásimas|Pinar del Río|22.55|-83.6|0
Las Lisas|Pinar del Río|22.86667|-83.38333|0
Las Llanadas|Pinar del Río|22.26923|-83.66636|0
Las Maravillas|Pinar del Río|22.25189|-83.82162|0
Las Martinas|Pinar del Río|21.96615|-84.14745|0
Las Marías|Pinar del Río|22.6|-83.33333|0
Las Marías|Pinar del Río|22.31667|-83.41667|0
Las Menudas|Pinar del Río|22.255|-84.17361|0
Las Mercedes|Pinar del Río|22.25|-83.86667|0
Las Niñas|Pinar del Río|22.31667|-83.83333|0
Las Ovas|Pinar del Río|22.43127|-83.59411|0
Las Palizadas|Pinar del Río|22.33333|-83.43333|0
Las Palmas|Pinar del Río|22.53333|-83.51667|0
Las Piedras|Pinar del Río|22.55|-83.46667|0
Las Pulgas|Pinar del Río|21.99879|-84.02927|0
Las Taironas|Pinar del Río|22.36724|-83.67717|0
Las Terrazas|Pinar del Río|22.84421|-82.94411|0
Las Tosas|Pinar del Río|22.30587|-84.33764|0
Las Tres Marías|Pinar del Río|22.35|-83.85|0
Las Tumbas|Pinar del Río|21.98085|-84.17552|0
Las Tumbas|Pinar del Río|22.48005|-83.86505|0
Las Verbenas|Pinar del Río|22.21667|-83.88333|0
Las Vírgenes|Pinar del Río|22.39361|-83.99194|0
Las Yaguas|Pinar del Río|22.66667|-83.96667|0
Las Yeguas|Pinar del Río|22.6695|-83.36944|0
Latas|Pinar del Río|22.56667|-83.45|0
Leoncio Sánchez|Pinar del Río|22.82948|-83.4852|0
Lima|Pinar del Río|22.41667|-83.6|0
Limones|Pinar del Río|22.10351|-84.1917|0
Llano de Manacas|Pinar del Río|22.69061|-83.7626|0
Loma Coleta|Pinar del Río|22.73571|-83.53418|0
Loma de Candela|Pinar del Río|22.63378|-83.33374|0
Loma de Candelaria|Pinar del Río|22.59782|-83.3801|0
Loma de la Jutía|Pinar del Río|22.53422|-83.42309|0
Loma del Ganso|Pinar del Río|22.34595|-83.71954|0
Los Caracoles|Pinar del Río|22.73333|-83.5|0
Los Cayos|Pinar del Río|21.96276|-84.07319|0
Los Cayuelos|Pinar del Río|21.85021|-84.94387|0
Los Cedros|Pinar del Río|22.56667|-83.43333|0
Los Ciegos|Pinar del Río|22.30611|-84.36639|0
Los Cocos|Pinar del Río|22.45|-83.53333|0
Los Cocos|Pinar del Río|22.28333|-83.81667|0
Los Cocos|Pinar del Río|22.5357|-83.21753|0
Los Cocos|Pinar del Río|22.4166|-83.59898|0
Los Gálvez|Pinar del Río|22.55|-83.56667|0
Los Gálvez|Pinar del Río|22.51667|-83.55|0
Los Jazmines|Pinar del Río|22.59236|-83.726|0
Los Machos|Pinar del Río|21.96667|-84.26667|0
Los Malcasados|Pinar del Río|22.31667|-84.3|0
Los Mameyes|Pinar del Río|21.97352|-84.20329|0
Los Mangos|Pinar del Río|22.43333|-83.75|0
Los Marañones|Pinar del Río|22.47601|-83.69949|0
Los Morales|Pinar del Río|22.50238|-83.53067|0
Los Naranjitos|Pinar del Río|22.67663|-83.48878|0
Los Palacios|Pinar del Río|22.58756|-83.24757|25703
Los Pelayos|Pinar del Río|22.23615|-83.79498|0
Los Pinos|Pinar del Río|22.23333|-83.85|0
Los Portales|Pinar del Río|22.24821|-84.04177|0
Los Pozos|Pinar del Río|22.55|-83.3|0
Los Pozos|Pinar del Río|22.51912|-83.93697|0
Los Pozos|Pinar del Río|22.49472|-83.74626|0
Los Quemaditos|Pinar del Río|22.53333|-83.86667|0
Los Ángeles|Pinar del Río|22.6|-83.25|0
Lote Cuatro|Pinar del Río|22.53333|-83.43333|0
Lote Prado|Pinar del Río|22.63333|-83.35|0
Lucilla|Pinar del Río|22.2|-84.31667|0
Luengo|Pinar del Río|22.30266|-83.67826|0
Lázaro|Pinar del Río|22.48333|-83.55|0
Macagua|Pinar del Río|22.53284|-83.9024|0
Macurijes|Pinar del Río|22.55|-83.25|0
Macurijes|Pinar del Río|22.51305|-84.15945|0
Maguelles|Pinar del Río|22.41269|-83.73946|0
Maguelles Uno|Pinar del Río|22.41246|-83.74374|0
Magueyes|Pinar del Río|22.78955|-83.52988|0
Majagua|Pinar del Río|22.41667|-83.65|0
Majagua|Pinar del Río|22.35|-83.8|0
Malcasado|Pinar del Río|22.31664|-84.32213|0
Malpotón|Pinar del Río|21.98059|-84.25473|0
Malpotón|Pinar del Río|21.97468|-84.27303|0
Mamey Chico|Pinar del Río|22.48333|-83.56667|0
Manacas|Pinar del Río|22.23829|-83.87125|0
Manacas|Pinar del Río|22.21594|-84.06084|0
Manga Larga|Pinar del Río|22.39003|-83.73118|0
Mangos|Pinar del Río|22.53333|-83.63333|0
Mangos|Pinar del Río|22.48333|-83.45|0
Manguito|Pinar del Río|22.5|-83.53333|0
Manguito|Pinar del Río|22.21667|-83.71667|0
Maniadero|Pinar del Río|22.41667|-83.58333|0
Manresa|Pinar del Río|22.5|-83.53333|0
Mantua|Pinar del Río|22.29172|-84.283|10797
Manuel Ascunce|Pinar del Río|22.37092|-83.52512|0
Manuel Lazo|Pinar del Río|21.98318|-84.2176|0
Manuel Rodriguez|Pinar del Río|22.67278|-83.70698|0
Manuel Sanguily|Pinar del Río|22.81572|-83.5234|0
Marabú|Pinar del Río|22.5|-83.55|0
Marcelino|Pinar del Río|22.73333|-83.51667|0
Marcelo Luis|Pinar del Río|22.65568|-83.68865|0
Marcos Vázquez|Pinar del Río|22.38944|-83.55136|0
Margajitas|Pinar del Río|22.84563|-83.4357|0
Margarita|Pinar del Río|22.5|-83.58333|0
Marilyn|Pinar del Río|22.54148|-83.49837|0
Marrero|Pinar del Río|22.2949|-83.83831|0
Martina|Pinar del Río|22.11667|-84.06667|0
Martí|Pinar del Río|22.14511|-84.13616|0
Martín Llera|Pinar del Río|22.66352|-83.94532|0
María|Pinar del Río|22.5|-83.56667|0
María Antonia|Pinar del Río|22.26833|-83.80806|0
María Antonia|Pinar del Río|22.75854|-83.72777|0
María La Gorda|Pinar del Río|21.81578|-84.49483|0
María Luisa|Pinar del Río|22.6|-83.35|0
Mascota|Pinar del Río|22.48333|-83.2|0
Masón|Pinar del Río|22.38315|-83.72751|0
Mauri|Pinar del Río|22.52217|-83.62551|0
Mayólica|Pinar del Río|22.45|-83.55|0
Media|Pinar del Río|22.83112|-83.48105|0
Media Luna|Pinar del Río|22.26667|-83.38333|0
Medio|Pinar del Río|22.38333|-83.95|0
Medio Dos|Pinar del Río|22.3|-83.41667|0
Medio Uno|Pinar del Río|22.3|-83.41667|0
Melones|Pinar del Río|22.27286|-83.8503|0
Meralla|Pinar del Río|22.58333|-83.46667|0
Mercurio|Pinar del Río|22.63333|-83.26667|0
Mereya|Pinar del Río|22.56667|-83.55|0
Mestanza|Pinar del Río|22.46149|-83.78452|0
Mezano|Pinar del Río|22.46667|-83.55|0
Mil Cumbres|Pinar del Río|22.75369|-83.38974|0
Milanés|Pinar del Río|22.56667|-83.33333|0
Mina Dora|Pinar del Río|22.38972|-84.10625|0
Mina La Constancia|Pinar del Río|22.69788|-83.67651|0
Minas de Matahambre|Pinar del Río|22.58692|-83.94567|34419
Mogote Uno|Pinar del Río|22.60385|-83.47032|0
Mojica|Pinar del Río|22.48333|-83.55|0
Molina|Pinar del Río|22.15787|-84.05511|0
Molino de Viento|Pinar del Río|22.15|-83.98333|0
Moncada|Pinar del Río|22.48333|-83.81667|0
Montaña|Pinar del Río|22.61098|-83.20744|0
Monte Alegre|Pinar del Río|22.46667|-83.61667|0
Monterrey|Pinar del Río|22.29212|-83.8325|0
Montezuelo|Pinar del Río|22.24059|-84.26144|0
Montolo|Pinar del Río|22.25722|-83.49333|0
Morejón|Pinar del Río|22.28569|-83.81361|0
Mártires de La Palma|Pinar del Río|22.72744|-83.61896|0
Máximo|Pinar del Río|22.51667|-83.46667|0
Naranjal|Pinar del Río|22.63333|-83.41667|0
Naranjal|Pinar del Río|22.18333|-84.13333|0
Naranjo|Pinar del Río|22.17041|-83.9851|0
Navarro los Galves|Pinar del Río|22.53806|-83.55472|0
Nino|Pinar del Río|22.16667|-84.1|0
Nombre de Dios|Pinar del Río|22.61667|-84.01667|0
Nuestra Señora de Regla|Pinar del Río|22.64194|-83.21139|0
Nuestra Señora de la Palma|Pinar del Río|22.23972|-83.43667|0
Nuestra Señora del Carmen|Pinar del Río|22.28333|-83.86667|0
Nueve y Medio a La Coloma|Pinar del Río|22.33843|-83.66125|0
Número Cuatro|Pinar del Río|22.48333|-83.6|0
Núñez|Pinar del Río|22.58333|-83.5|0
Ocho a La Coloma|Pinar del Río|22.34863|-83.66305|0
Ocho a San Juan|Pinar del Río|22.35904|-83.74653|0
Ojo de Agua|Pinar del Río|22.36667|-83.45|0
Ojo de Agua|Pinar del Río|22.44886|-83.90976|0
Ojo de Agua|Pinar del Río|22.73753|-83.77561|0
Once a La Central|Pinar del Río|22.47784|-83.6216|0
Pablo|Pinar del Río|22.55|-83.6|0
Padrón|Pinar del Río|22.26667|-83.8|0
Palizadas|Pinar del Río|22.22556|-83.66472|0
Palma Sola|Pinar del Río|22.44714|-80.64802|0
Palma Sola|Pinar del Río|21.92004|-84.72518|0
Palmarejo|Pinar del Río|22.08333|-84.11667|0
Palmarito|Pinar del Río|22.61667|-83.3|0
Palmarito|Pinar del Río|22.46667|-83.15|0
Palmarito|Pinar del Río|22.43333|-83.75|0
Palmarito|Pinar del Río|21.96239|-84.12142|0
Palmas Jimaguas|Pinar del Río|22.5|-83.58333|0
Palmira|Pinar del Río|22.56667|-83.38333|0
Palo Blanco|Pinar del Río|22.48333|-83.88333|0
Palo Seco|Pinar del Río|22.72087|-83.81245|0
Palomar|Pinar del Río|22.35|-83.65|0
Pamplona|Pinar del Río|22.17176|-83.93456|0
Pan de Azúcar|Pinar del Río|22.6253|-83.8259|0
Pancho Pérez Dos|Pinar del Río|22.27222|-83.80559|0
Pancho Pérez Uno|Pinar del Río|22.27265|-83.81732|0
Paradero de Sábalo|Pinar del Río|22.16946|-83.9754|0
Paraíso|Pinar del Río|22.5|-83.53333|0
Pasada de Marín|Pinar del Río|21.95669|-84.05946|0
Paso Leona|Pinar del Río|22.13333|-84.06667|0
Paso Quemado|Pinar del Río|22.57341|-83.3082|0
Paso Real de San Diego|Pinar del Río|22.55584|-83.30907|0
Paso Viejo|Pinar del Río|22.53333|-83.65|0
Paso de Piedras|Pinar del Río|22.5|-83.61667|0
Paso de San Lorenzo|Pinar del Río|22.33333|-83.48333|0
Paso de la Cadena|Pinar del Río|22.36667|-83.46667|0
Paso del Pinar|Pinar del Río|22.4|-83.18333|0
Paso las Piedras|Pinar del Río|22.10972|-83.99167|0
Pedro Rodríguez|Pinar del Río|22.15177|-84.05385|0
Pedroso|Pinar del Río|22.29167|-83.82417|0
Peralejal|Pinar del Río|22.14786|-84.09805|0
Peralejar|Pinar del Río|22.38333|-83.5|0
Perico García|Pinar del Río|22.61797|-83.27833|0
Pesquero|Pinar del Río|22.38222|-84.02722|0
Pica Pica|Pinar del Río|22.44262|-83.93091|0
Piedra Blanca|Pinar del Río|22.41855|-83.77952|0
Piedras|Pinar del Río|22.25517|-83.89671|0
Pilotos|Pinar del Río|22.53275|-83.61419|0
Pinal Ciego|Pinar del Río|22.46667|-84.25|0
Pinar Llano|Pinar del Río|22.55|-83.53333|0
Pinar de Pereda|Pinar del Río|22.31613|-83.76302|0
Pinar del Río|Pinar del Río|22.41649|-83.69657|186990
Pino Gordo|Pinar del Río|22.32534|-84.34283|0
Pino Solo|Pinar del Río|22.26297|-83.69034|0
Pino Solo|Pinar del Río|22.517|-83.69313|0
Pino Solo|Pinar del Río|22.25502|-83.66885|0
Pizarro|Pinar del Río|22.33333|-84.33333|0
Piñar de la Catalina|Pinar del Río|22.40972|-83.21833|0
Placencia|Pinar del Río|22.31667|-83.65|0
Plan Forestal|Pinar del Río|22.19895|-84.16571|0
Playa Bailén|Pinar del Río|22.12255|-83.97362|0
Playa Boca de Galafre|Pinar del Río|22.17075|-83.90894|0
Playa Dayaniguas|Pinar del Río|22.34276|-83.26917|0
Playa El Guanal|Pinar del Río|22.22192|-83.38867|0
Playa La Salina|Pinar del Río|22.16484|-83.76555|0
Playa Pajarito|Pinar del Río|22.82317|-83.58635|0
Playa Vieja|Pinar del Río|22.16667|-83.9|0
Playa de Galafre|Pinar del Río|22.16778|-83.97639|0
Playuela|Pinar del Río|22.72773|-83.79192|0
Pollera Herradura|Pinar del Río|22.52495|-83.41888|0
Polles|Pinar del Río|22.41667|-83.53333|0
Pomarosa|Pinar del Río|22.53333|-83.63333|0
Pons|Pinar del Río|22.54882|-83.89772|0
Portilla|Pinar del Río|22.3|-83.8|0
Portilla|Pinar del Río|22.18333|-83.93333|0
Porvenir|Pinar del Río|22.61667|-83.31667|0
Porvenir|Pinar del Río|22.25|-83.81667|0
Porvienir|Pinar del Río|22.23333|-83.78333|0
Potosí|Pinar del Río|22.61667|-83.4|0
Pozo|Pinar del Río|22.73889|-83.75417|0
Pozo Caimán|Pinar del Río|22.16667|-83.95|0
Pozo del Caimán|Pinar del Río|22.16917|-83.91056|0
Progreso|Pinar del Río|22.3|-84.01667|0
Providencia|Pinar del Río|22.23556|-83.83|0
Pueblo Largo|Pinar del Río|22.43561|-84.22126|0
Pueblo Nuevo|Pinar del Río|22.46194|-84.21444|0
Pueblo la Gloria|Pinar del Río|22.31667|-83.8|0
Puente Cuyaguateje|Pinar del Río|22.14895|-84.07189|0
Puente Ojo de Agua|Pinar del Río|22.38333|-83.38333|0
Puente de Cabezas|Pinar del Río|22.47389|-83.86611|0
Puercos|Pinar del Río|22.18333|-83.95|0
Puerta de Golpe|Pinar del Río|22.45005|-83.54292|0
Puerta de Vivanco|Pinar del Río|22.45|-83.41667|0
Puerto Esperanza|Pinar del Río|22.76879|-83.73159|3331
Puerto del Guardiero|Pinar del Río|22.46667|-83.28333|0
Punta Gorda|Pinar del Río|22.55|-83.55|0
Punta Gorda|Pinar del Río|22.50185|-83.55156|0
Punta San Juan|Pinar del Río|22.46667|-83.63333|0
Punta de Cartas|Pinar del Río|22.16977|-83.83171|0
Punta de Fisga|Pinar del Río|22.18333|-83.48333|0
Punta de Herradura|Pinar del Río|22.46667|-83.4|0
Punta de Santa Clara|Pinar del Río|22.46667|-83.43333|0
Punta de la Leña|Pinar del Río|22.53333|-83.55|0
Punta de la Sierra|Pinar del Río|22.31636|-84.00229|0
Punta de la Sierra|Pinar del Río|22.31278|-83.99917|0
Punto Rajado|Pinar del Río|22.53333|-83.15|0
Purísima|Pinar del Río|22.43333|-83.66667|0
Quince a La Coloma|Pinar del Río|22.29357|-83.64574|0
Rafael Ferro|Pinar del Río|22.67629|-83.55871|0
Ramona|Pinar del Río|22.19833|-84.19417|0
Ramones|Pinar del Río|22.55|-83.31667|0
Ramones|Pinar del Río|22.19753|-83.90884|0
Recompensa|Pinar del Río|22.66667|-83.21667|0
Reconcentro|Pinar del Río|22.73333|-83.63333|0
Reforma|Pinar del Río|22.54333|-83.60444|0
Reina Chiquita|Pinar del Río|22.55|-83.45|0
Reparto La Conchita|Pinar del Río|22.45579|-83.6489|0
República de Chile|Pinar del Río|22.66265|-83.67449|0
Rincón|Pinar del Río|22.53333|-83.56667|0
Rincón Hondo|Pinar del Río|22.26667|-83.65|0
Rincón de la Ceiba|Pinar del Río|22.36667|-83.81667|0
Roncali|Pinar del Río|21.86676|-84.95107|0
Rosario|Pinar del Río|22.36667|-83.65|0
Rosario|Pinar del Río|22.3|-84.8|0
Rosita|Pinar del Río|22.67167|-83.79889|0
Royal|Pinar del Río|22.5032|-83.44854|0
Ruiz|Pinar del Río|22.31426|-83.4638|0
Río Blanco|Pinar del Río|22.80781|-83.59087|0
Río Feo|Pinar del Río|22.3499|-83.75378|0
Río Hondo|Pinar del Río|22.49541|-83.57219|0
Río Seco|Pinar del Río|22.31663|-83.80349|0
Río Verde|Pinar del Río|22.1|-84.2|0
Río del Medio|Pinar del Río|22.61391|-84.07799|0
Saavedra|Pinar del Río|22.29113|-83.8115|0
Sabana|Pinar del Río|22.3|-83.66667|0
Sabana Lamar|Pinar del Río|22.15972|-83.95083|0
Sabana de Paula|Pinar del Río|22.61667|-83.2|0
Sabana del Camino|Pinar del Río|22.55|-83.4|0
Sabanas Llanas|Pinar del Río|22.38333|-83.95|0
Sabanas Malas|Pinar del Río|22.1|-84.08333|0
Sabanas Párragas|Pinar del Río|22.26949|-83.72124|0
Sabanas de Molina|Pinar del Río|22.46462|-83.87176|0
Sabanetón|Pinar del Río|22.56667|-83.48333|0
Sabino Pupo|Pinar del Río|22.37013|-84.01592|0
Sabino Pupo|Pinar del Río|22.35782|-83.51484|0
Safa|Pinar del Río|22.36667|-83.7|0
Sagua|Pinar del Río|22.7758|-83.403|0
Saludes|Pinar del Río|22.35|-83.78333|0
Saludes|Pinar del Río|22.33333|-83.8|0
San Andrés|Pinar del Río|22.66982|-83.56709|0
San Antonio|Pinar del Río|22.61667|-83.3|0
San Antonio|Pinar del Río|22.24611|-83.74139|0
San Aurelio|Pinar del Río|22.56667|-83.31667|0
San Benito|Pinar del Río|22.25194|-83.81972|0
San Carlos|Pinar del Río|22.63139|-83.16972|0
San Carlos|Pinar del Río|22.39235|-83.96834|0
San Cayetano|Pinar del Río|22.72747|-83.74948|0
San Diego de Los Baños|Pinar del Río|22.64711|-83.36829|1643
San Felipe|Pinar del Río|22.5|-83.58333|0
San Felipe|Pinar del Río|22.26832|-84.26518|0
San Felipe|Pinar del Río|22.49191|-83.40387|0
San Francisco|Pinar del Río|22.76667|-83.73333|0
San Francisco|Pinar del Río|22.35|-83.43333|0
San Francisco|Pinar del Río|22.13639|-84.05|0
San Francisco|Pinar del Río|22.20048|-84.34825|0
San Gregorio|Pinar del Río|22.55|-83.25|0
San José|Pinar del Río|22.46667|-83.58333|0
San José|Pinar del Río|22.41667|-83.56667|0
San José|Pinar del Río|22.36667|-83.48333|0
San José|Pinar del Río|22.26222|-83.69083|0
San José|Pinar del Río|22.19306|-84.15222|0
San José|Pinar del Río|22.28474|-84.02054|0
San Juan|Pinar del Río|22.13333|-84.06667|0
San Juan|Pinar del Río|22.1|-84.05|0
San Juan de Río Blanco|Pinar del Río|22.8|-83.56667|0
San Juan y Martínez|Pinar del Río|22.27953|-83.84009|0
San Julián|Pinar del Río|22.11017|-84.15611|0
San Julián|Pinar del Río|21.98333|-84.56667|0
San Laureano|Pinar del Río|22.41667|-83.95|0
San Lorenzo|Pinar del Río|22.35|-83.5|0
San Luis|Pinar del Río|22.27829|-83.76086|6690
San Martín|Pinar del Río|22.56667|-83.31667|0
San Mateo|Pinar del Río|22.35|-83.7|0
San Miguel|Pinar del Río|22.26667|-84.03333|0
San Miguel|Pinar del Río|22.25|-84.05|0
San Miguel|Pinar del Río|22.25|-83.76667|0
San Nicolás|Pinar del Río|22.34088|-83.78047|0
San Pedro|Pinar del Río|22.68333|-83.18333|0
San Pedro|Pinar del Río|22.30889|-83.65444|0
San Pedro|Pinar del Río|22.28333|-83.78333|0
San Pedro|Pinar del Río|22.23333|-83.76667|0
San Pedro|Pinar del Río|22.21667|-84.05|0
San Rafael|Pinar del Río|22.41667|-83.51667|0
San Rafael|Pinar del Río|22.4|-83.66667|0
San Ramón|Pinar del Río|22.54058|-84.14303|0
San Ramón|Pinar del Río|22.51703|-84.15531|0
San Remigio|Pinar del Río|22.5|-83.45|0
San Simón de las Cuchillas|Pinar del Río|22.26501|-83.90129|0
San Vicente|Pinar del Río|22.3|-83.4|0
San Vicente|Pinar del Río|22.69149|-83.72255|0
San Vicente|Pinar del Río|22.35656|-83.68051|0
San Víctor|Pinar del Río|22.30472|-83.71972|0
San Waldo|Pinar del Río|22.05987|-84.00308|0
Sandino|Pinar del Río|22.08024|-84.20345|0
Sandoval|Pinar del Río|22.3981|-83.72195|0
Sansueña|Pinar del Río|22.16667|-84.11667|0
Santa Ana|Pinar del Río|22.61667|-83.31667|0
Santa Ana|Pinar del Río|22.42944|-84.20028|0
Santa Ana|Pinar del Río|22.3187|-83.77413|0
Santa Bárbara|Pinar del Río|22.40388|-83.33378|0
Santa Bárbara|Pinar del Río|22.28333|-83.78333|0
Santa Bárbara|Pinar del Río|22.09596|-84.07221|0
Santa Damiana|Pinar del Río|22.30522|-83.80644|0
Santa Elena|Pinar del Río|22.48306|-83.53306|0
Santa Elena|Pinar del Río|22.28333|-83.76667|0
Santa Elena|Pinar del Río|22.18333|-84.08333|0
Santa Elisa|Pinar del Río|22.63333|-83.36667|0
Santa Fe|Pinar del Río|22.6|-83.7|0
Santa Fe|Pinar del Río|22.29522|-83.75059|0
Santa Irene|Pinar del Río|22.51667|-83.51667|0
Santa Isabel|Pinar del Río|22.23333|-83.76667|0
Santa Isabel|Pinar del Río|22.35986|-84.30343|0
Santa Isabel|Pinar del Río|22.29853|-83.82859|0
Santa Isabel Dos|Pinar del Río|22.41667|-83.51667|0
Santa Isabel Uno|Pinar del Río|22.41667|-83.51667|0
Santa Juana|Pinar del Río|22.4|-83.58333|0
Santa Lucía|Pinar del Río|22.66265|-83.9644|0
Santa Lutgarda|Pinar del Río|22.4|-83.98333|0
Santa María|Pinar del Río|22.53704|-83.47978|0
Santa María|Pinar del Río|22.35|-83.78333|0
Santa María|Pinar del Río|22.33333|-83.7|0
Santa María|Pinar del Río|22.25222|-83.77917|0
Santa María|Pinar del Río|22.28602|-83.70322|0
Santa María|Pinar del Río|22.3682|-84.32159|0
Santa Mónica|Pinar del Río|22.52088|-83.30537|0
Santa Nicolasa de Ballesteros|Pinar del Río|22.28333|-83.75|0
Santa Nidia|Pinar del Río|22.28333|-83.78333|0
Santa Rita|Pinar del Río|22.31917|-84.00917|0
Santa Rita|Pinar del Río|22.4887|-83.95733|0
Santa Rosa|Pinar del Río|22.49113|-83.5745|0
Santa Rosa|Pinar del Río|22.27444|-83.52306|0
Santa Rosa|Pinar del Río|22.25|-83.66667|0
Santa Rosa|Pinar del Río|22.23333|-83.66667|0
Santa Rosa|Pinar del Río|22.21667|-83.88333|0
Santa Rosa|Pinar del Río|22.18278|-84.12583|0
Santa Sofía|Pinar del Río|22.35|-83.45|0
Santa Teresa|Pinar del Río|22.58333|-83.25|0
Santa Teresa|Pinar del Río|22.51677|-83.4034|0
Santa Teresa|Pinar del Río|22.48333|-83.4|0
Santa Teresa|Pinar del Río|22.47444|-83.30111|0
Santa Teresa|Pinar del Río|22.14793|-84.05736|0
Santa Teresa|Pinar del Río|22.13119|-84.01223|0
Santa Teresita|Pinar del Río|22.56667|-83.46667|0
Santo Domingo|Pinar del Río|22.64148|-83.21032|0
Santo Domingo|Pinar del Río|22.36667|-83.73333|0
Santos Cruz|Pinar del Río|22.78325|-83.6376|0
Santos Cruz|Pinar del Río|22.73615|-83.77408|0
Secadero de Arroz|Pinar del Río|22.26667|-83.65|0
Seis a La Coloma|Pinar del Río|22.36018|-83.66972|0
Seis de Mantua|Pinar del Río|22.20248|-84.14374|0
Seis y Medio a Luis Lazo|Pinar del Río|22.43846|-83.7467|0
Seis y Medio a San Juan|Pinar del Río|22.36358|-83.73927|0
Siempre Viva|Pinar del Río|22.31337|-83.64989|0
Sierra|Pinar del Río|22.66137|-83.27225|0
Siete Palmas|Pinar del Río|22.48333|-83.53333|0
Siete a Viñales|Pinar del Río|22.4669|-83.68412|0
Siete y Medio a San Juan|Pinar del Río|22.36301|-83.74533|0
Sitio Abajo|Pinar del Río|22.65167|-83.99|0
Sitio Morales|Pinar del Río|22.66861|-83.81583|0
Sitio Morales|Pinar del Río|22.71424|-83.82324|0
Sobrantes de Santa María|Pinar del Río|22.31667|-83.7|0
Soledad|Pinar del Río|22.60213|-83.35097|0
Sumidero|Pinar del Río|22.4469|-83.90393|0
Sumorriba|Pinar del Río|22.66667|-83.23333|0
Surí|Pinar del Río|22.18722|-84.09175|0
Sábalo|Pinar del Río|22.1771|-83.96938|0
Tabares|Pinar del Río|22.35864|-83.45701|0
Tabares|Pinar del Río|22.26667|-83.76667|0
Tamarindo|Pinar del Río|22.28333|-83.83333|0
Tarabico|Pinar del Río|22.28333|-83.8|0
Taurino|Pinar del Río|22.41264|-83.78545|0
Tecnológico del Tabaco|Pinar del Río|22.34055|-83.67903|0
Teherán|Pinar del Río|22.30065|-83.77058|0
Tenería|Pinar del Río|22.18825|-84.20442|0
Teresita|Pinar del Río|22.28333|-83.78333|0
Tierra Baja|Pinar del Río|22.30322|-83.81592|0
Tinguillo|Pinar del Río|22.23333|-83.83333|0
Tirado|Pinar del Río|22.25012|-83.73896|0
Tomás León|Pinar del Río|22.30211|-83.79665|0
Tongonina|Pinar del Río|22.16444|-84.26528|0
Torralba|Pinar del Río|22.18333|-83.91667|0
Tortuga|Pinar del Río|22.82156|-83.49374|0
Tranca|Pinar del Río|22.34707|-83.7631|0
Trece a La Coloma|Pinar del Río|22.30887|-83.65409|0
Trece a Mantua|Pinar del Río|22.19314|-84.19703|0
Trece a Viñales|Pinar del Río|22.5188|-83.68908|0
Trece de Marzo|Pinar del Río|22.47151|-83.64589|0
Tres Caminos|Pinar del Río|22.25|-83.66667|0
Tres Porciento|Pinar del Río|22.74009|-83.72305|0
Trinidad|Pinar del Río|22.61667|-83.36667|0
Trujillo|Pinar del Río|22.28937|-83.84516|0
Tumbadero|Pinar del Río|22.27194|-84.05139|0
Uno y Medio al Guayabo|Pinar del Río|22.42968|-83.76337|0
Valido|Pinar del Río|22.53333|-83.56667|0
Valle|Pinar del Río|22.29581|-83.81139|0
Valle Ancón|Pinar del Río|22.65706|-83.74541|0
Valle San Juan|Pinar del Río|21.9353|-84.34945|0
Valverde Dos|Pinar del Río|22.55058|-83.32792|0
Valverde Uno|Pinar del Río|22.54671|-83.33431|0
Vega|Pinar del Río|22.65|-83.55|0
Vega|Pinar del Río|22.61194|-83.70972|0
Vega Larga|Pinar del Río|22.6023|-83.71422|0
Vega Montes|Pinar del Río|22.46186|-83.64466|0
Vega Morón|Pinar del Río|22.13333|-84.08333|0
Vega Nueva|Pinar del Río|22.26322|-83.82978|0
Vega Nueva|Pinar del Río|22.25306|-83.73667|0
Veinte de Mayo|Pinar del Río|22.20035|-84.18799|0
Veintiuno a La Coloma|Pinar del Río|22.26173|-83.60082|0
Vidal|Pinar del Río|22.45663|-83.6842|0
Viet Nam Heróico|Pinar del Río|22.37456|-84.01731|0
Viguetal|Pinar del Río|22.1|-84.1|0
Villa Nueva|Pinar del Río|22.31667|-83.8|0
Villa Raquel|Pinar del Río|22.51667|-83.5|0
Villamil|Pinar del Río|22.31667|-83.81667|0
Villaverde|Pinar del Río|22.18333|-84.08333|0
Vista Alegre|Pinar del Río|22.73333|-83.61667|0
Vista Alegre|Pinar del Río|22.8009|-83.51758|0
Vista Hermosa|Pinar del Río|22.65|-83.35|0
Vista Hermosa|Pinar del Río|22.45|-83.53333|0
Vista Hermosa|Pinar del Río|22.3768|-83.76603|0
Vista Hermosa|Pinar del Río|22.42116|-84.26891|0
Vivanco|Pinar del Río|22.45111|-83.40993|0
Vivero|Pinar del Río|22.28333|-83.81667|0
Viñales|Pinar del Río|22.61892|-83.70694|27129
Vladimir Ilich Lenin|Pinar del Río|22.74039|-83.53786|0
Yabunales|Pinar del Río|22.51667|-83.55|0
Yera|Pinar del Río|22.30916|-83.64426|0
Zamacois|Pinar del Río|22.33333|-83.73333|0
Zarzal|Pinar del Río|22.21667|-84.08333|0
Zumalacarry|Pinar del Río|22.56067|-83.15784|0
Abel Santamaría Pueblo Nuevo|Sancti Spíritus|21.95451|-79.49394|0
Abel Santamaría Pueblo Viejo|Sancti Spíritus|21.95801|-79.49562|0
Acueducto Saltadero|Sancti Spíritus|22.14256|-79.41576|0
Adelita|Sancti Spíritus|21.99139|-78.97861|0
Agabama|Sancti Spíritus|22.12772|-79.74935|0
Agua|Sancti Spíritus|21.75|-79.66111|0
Agua Santa|Sancti Spíritus|22.2363|-79.0889|0
Aguachile|Sancti Spíritus|21.67191|-79.45502|0
Aguada|Sancti Spíritus|22.25095|-79.11442|0
Aguada de Carrillo|Sancti Spíritus|22.22903|-79.16031|0
Aguada de Pasajeros|Sancti Spíritus|22.25472|-79.1125|0
Aguadita|Sancti Spíritus|21.72259|-79.52413|0
Aguadita Dos|Sancti Spíritus|22.15835|-79.69917|0
Alberto Delgado|Sancti Spíritus|21.7632|-79.77158|0
Algaba|Sancti Spíritus|21.87225|-79.8245|0
Algaba|Sancti Spíritus|21.87413|-79.82333|0
Algarrobo|Sancti Spíritus|21.97262|-79.8779|0
Alicante|Sancti Spíritus|21.98567|-79.39938|0
Almendrón|Sancti Spíritus|21.70258|-79.196|0
Almiquí|Sancti Spíritus|22.35389|-79.17944|0
Altagracia|Sancti Spíritus|22.06667|-79.76667|0
Alto Cedro|Sancti Spíritus|22.03333|-79.03333|0
Alunao|Sancti Spíritus|22.19415|-79.07067|0
Alunao|Sancti Spíritus|22.19341|-79.07155|0
Antonio Guiteras|Sancti Spíritus|22.099|-79.17984|0
Aracas|Sancti Spíritus|21.80773|-79.83517|0
Aracelio Iglesias|Sancti Spíritus|22.31668|-79.07495|0
Aracelio Iglesias|Sancti Spíritus|22.31508|-79.07554|0
Aramís Pérez|Sancti Spíritus|22.06776|-79.5577|0
Aridanes|Sancti Spíritus|22.32839|-78.99556|0
Aridanes Viejo|Sancti Spíritus|22.30855|-79.0028|0
Arroyo Blanco|Sancti Spíritus|22.03477|-79.08459|0
Arroyo Grande|Sancti Spíritus|22.05594|-79.35152|0
Arroyo Manacas|Sancti Spíritus|22.05379|-79.51978|0
Augusto César Sandino|Sancti Spíritus|22.34088|-79.29921|0
Bacuino de Galí|Sancti Spíritus|21.83333|-79.38333|0
Bacuino de Reyes|Sancti Spíritus|21.85|-79.35|0
Bamburanao|Sancti Spíritus|22.29088|-79.29877|0
Banao|Sancti Spíritus|21.82696|-79.56879|0
Batey Colorado|Sancti Spíritus|22.25282|-79.29709|0
Batey del Medio|Sancti Spíritus|22.24924|-79.19663|0
Bella Mota|Sancti Spíritus|22.15367|-79.11024|0
Bellamota|Sancti Spíritus|22.16667|-79.06667|0
Bernal Cinco|Sancti Spíritus|21.83344|-79.08764|0
Bernal Cuatro|Sancti Spíritus|21.84243|-79.09143|0
Bernal Cuatro|Sancti Spíritus|21.843|-79.09142|0
Bernal Uno|Sancti Spíritus|21.85965|-79.11558|0
Bijabo|Sancti Spíritus|22.0275|-79.35861|0
Bijabo|Sancti Spíritus|21.90347|-79.80575|0
Blanquizal|Sancti Spíritus|21.89576|-79.24765|0
Blanquizal|Sancti Spíritus|21.81478|-79.4804|0
Boca Corrales|Sancti Spíritus|22.11667|-79.43333|0
Bofill|Sancti Spíritus|22.36044|-79.26833|0
Boquerones Dos|Sancti Spíritus|21.79471|-79.3039|0
Boquerones Uno|Sancti Spíritus|21.77871|-79.28658|0
Bramadero|Sancti Spíritus|22.23346|-79.42173|0
Brígido|Sancti Spíritus|21.76821|-79.33709|0
Buen Consejo|Sancti Spíritus|22.23333|-79.26667|0
Buena Vista|Sancti Spíritus|21.76485|-79.36054|0
Buena Vista|Sancti Spíritus|21.99602|-79.38215|0
Buenavista|Sancti Spíritus|21.83333|-79.9|0
Cabagancito|Sancti Spíritus|21.90359|-80.06431|0
Cabaiguán|Sancti Spíritus|22.0784|-79.49626|44515
Cabeza de Vaca|Sancti Spíritus|22.12867|-79.67767|0
Cacahual|Sancti Spíritus|22.26824|-79.12504|0
Cacahual|Sancti Spíritus|22.16667|-79.03333|0
Cacahual de Avispa|Sancti Spíritus|22.09322|-79.6092|0
Cacahual de Pozas|Sancti Spíritus|22.10085|-79.6184|0
Cachopo|Sancti Spíritus|21.83833|-79.18639|0
Cafetal|Sancti Spíritus|22.13853|-79.22965|0
Caguasal|Sancti Spíritus|22.15919|-79.76553|0
Caguazal|Sancti Spíritus|21.7396|-79.14932|0
Cagüeira|Sancti Spíritus|21.70079|-79.56705|0
Caimiabo|Sancti Spíritus|21.72928|-79.31985|0
Caimiabo Arriba|Sancti Spíritus|21.8|-79.31667|0
Caja de Agua|Sancti Spíritus|22.03487|-79.40827|0
Calabaza|Sancti Spíritus|21.96111|-80.0375|0
Calienes|Sancti Spíritus|22.21712|-79.04089|0
Camaján|Sancti Spíritus|22.33902|-79.25743|0
Camaján|Sancti Spíritus|22.33969|-79.25822|0
Cambao|Sancti Spíritus|22.38418|-79.35272|0
Camilo Cienfuegos|Sancti Spíritus|22.06206|-79.56897|0
Camilo Marín|Sancti Spíritus|21.7|-79.63333|0
Canarias|Sancti Spíritus|22.24862|-79.30215|0
Cancio|Sancti Spíritus|21.93333|-79.51667|0
Candelaria|Sancti Spíritus|21.77708|-79.41152|0
Cangulito|Sancti Spíritus|21.88078|-79.5725|0
Cansavaca|Sancti Spíritus|22.07537|-79.04679|0
Canta Rana|Sancti Spíritus|21.68279|-79.47928|0
Cantabrava|Sancti Spíritus|22.26667|-79.33333|0
Caracusey|Sancti Spíritus|21.84577|-79.78981|0
Caragüí|Sancti Spíritus|22.28386|-79.28716|0
Carboney|Sancti Spíritus|22.06954|-79.47402|0
Carbó|Sancti Spíritus|22.36627|-79.25763|0
Cariblanca|Sancti Spíritus|22.06486|-79.65754|0
Carmencita|Sancti Spíritus|22.01836|-79.28571|0
Casa Zinc|Sancti Spíritus|22.13808|-79.65434|0
Casa de Tablas|Sancti Spíritus|21.95883|-79.87527|0
Casa de Tejas|Sancti Spíritus|21.74639|-79.40371|0
Casas Nuevas|Sancti Spíritus|22.09902|-79.26067|0
Casilda|Sancti Spíritus|21.76133|-79.99031|0
Catalino Gallo|Sancti Spíritus|21.91417|-79.13167|0
Cayetano|Sancti Spíritus|21.95|-79.15|0
Cayo Alto|Sancti Spíritus|22.34745|-79.28458|0
Cañamabo|Sancti Spíritus|21.83333|-79.81667|0
Ceiba de Mainicú|Sancti Spíritus|21.83333|-79.76667|0
Cejas de Pedro Barba|Sancti Spíritus|22.2122|-79.38897|0
Celorio|Sancti Spíritus|21.87417|-79.24222|0
Centeno|Sancti Spíritus|22.30524|-79.19005|0
Centro Comunal Manuel M. Brito|Sancti Spíritus|22.20194|-79.31|0
Chambelón|Sancti Spíritus|21.97962|-79.45783|0
Chorrera|Sancti Spíritus|21.7936|-79.33519|0
Chorrerón|Sancti Spíritus|22.24972|-79.10417|0
Chucho Habana|Sancti Spíritus|22.16205|-79.6648|0
Chucho Rúa|Sancti Spíritus|22.14253|-79.75516|0
Chucho Torres|Sancti Spíritus|22.05823|-79.75236|0
Ciego Abajo del Caballo|Sancti Spíritus|21.81667|-79.28333|0
Ciego Alto|Sancti Spíritus|21.72171|-79.45197|0
Ciego Caballo|Sancti Spíritus|21.87523|-79.24421|0
Ciego Gallego|Sancti Spíritus|21.71667|-79.68333|0
Ciego de Guacará|Sancti Spíritus|21.71667|-79.45|0
Ciro Redondo|Sancti Spíritus|22.03333|-79.26667|0
Claudio|Sancti Spíritus|22.34911|-79.20998|0
Cocoíto de Velas|Sancti Spíritus|22.15|-79.41667|0
Collazo|Sancti Spíritus|22.30063|-78.98419|0
Cometa|Sancti Spíritus|21.89694|-79.22611|0
Condado|Sancti Spíritus|21.87596|-79.84008|38248
Congojas|Sancti Spíritus|21.75|-79.78333|0
Congreso Campesino|Sancti Spíritus|22.17292|-79.68768|0
Constancia|Sancti Spíritus|22.27071|-79.05016|0
Cooperativa|Sancti Spíritus|22.02834|-78.99685|0
Cooperativa|Sancti Spíritus|22.25452|-79.08217|0
Corina|Sancti Spíritus|22.04127|-79.75774|0
Corojal|Sancti Spíritus|21.86158|-79.88423|0
Coronel Justo Sánchez|Sancti Spíritus|21.85528|-79.10806|0
Corralillo|Sancti Spíritus|21.76667|-79.35|0
Corte de Leña|Sancti Spíritus|21.85|-79.71667|0
Cristales|Sancti Spíritus|21.98071|-79.03673|0
Crucero Bandomo|Sancti Spíritus|21.84133|-79.84771|0
Crucero Barquero|Sancti Spíritus|21.94941|-79.11872|0
Crucero Quemadito|Sancti Spíritus|22.10696|-79.64912|0
Crucero de Trilladeras|Sancti Spíritus|21.94148|-79.05928|0
Cruz de Neiva|Sancti Spíritus|22.08494|-79.4476|0
Cuarto de Tierra|Sancti Spíritus|22.18751|-79.40354|0
Cuatro Caminos|Sancti Spíritus|21.70739|-79.53197|0
Cuatro Caminos|Sancti Spíritus|21.76802|-79.41339|0
Cuatro Caminos|Sancti Spíritus|22.22187|-79.3412|0
Cuatro Congreso|Sancti Spíritus|21.92205|-79.62606|0
Cuatro Esquina de Paura|Sancti Spíritus|22.14928|-79.60099|0
Cuatro Esquinas de Neiva|Sancti Spíritus|22.13714|-79.43125|0
Cuatro Esquinas de Santa Lucia|Sancti Spíritus|22.06393|-79.53181|0
Cuatro Veredas|Sancti Spíritus|22.07024|-79.63779|0
Curva de Neiva|Sancti Spíritus|22.10184|-79.47386|0
Curva de Punta Diamante|Sancti Spíritus|22.09697|-79.51561|0
Cuyují|Sancti Spíritus|21.75706|-79.84632|0
Dagamal|Sancti Spíritus|22.06513|-79.12745|0
Dagamal|Sancti Spíritus|22.06333|-79.12806|0
Delicias|Sancti Spíritus|21.79411|-79.86391|0
Desembarco del Granma|Sancti Spíritus|22.04422|-79.28338|0
Diecinueve de Abril|Sancti Spíritus|22.17889|-79.76567|0
Diecisiete de Mayo|Sancti Spíritus|22.04147|-79.63368|0
Diecisiete de Mayo|Sancti Spíritus|21.92278|-80.03311|0
Diez Caballerías|Sancti Spíritus|21.95|-79.1|0
Distrito Cañero|Sancti Spíritus|22.04952|-79.44951|0
Dos Marías|Sancti Spíritus|21.77611|-79.10417|0
Dos Ríos|Sancti Spíritus|21.95201|-79.35758|0
Dos Victorias|Sancti Spíritus|21.99298|-79.37572|0
Echenique|Sancti Spíritus|22.15863|-79.43483|0
Edén|Sancti Spíritus|22.01886|-79.27235|0
El Amparo|Sancti Spíritus|21.81769|-79.85813|0
El Arriero|Sancti Spíritus|22.01335|-79.5882|0
El Bajao|Sancti Spíritus|22.04899|-79.48976|0
El Baño|Sancti Spíritus|22.22224|-79.07281|0
El Bejuco|Sancti Spíritus|21.88386|-79.26387|0
El Cabaret|Sancti Spíritus|21.9882|-79.2621|0
El Cafetal|Sancti Spíritus|22.1825|-79.24306|0
El Cafetal|Sancti Spíritus|21.86667|-79.81667|0
El Cafetal|Sancti Spíritus|21.89745|-79.49206|0
El Caney|Sancti Spíritus|21.71481|-79.6132|0
El Caney|Sancti Spíritus|21.71487|-79.61338|0
El Capitolio|Sancti Spíritus|21.85115|-79.52575|0
El Cayo|Sancti Spíritus|21.81667|-79.83333|0
El Cedro|Sancti Spíritus|21.64333|-79.21389|0
El Chillito|Sancti Spíritus|21.71667|-79.3|0
El Cieguito|Sancti Spíritus|21.82586|-79.18169|0
El Cinco|Sancti Spíritus|21.95439|-79.18406|0
El Cocal|Sancti Spíritus|22.06641|-79.50636|0
El Colorado|Sancti Spíritus|22.09328|-79.51244|0
El Colorado|Sancti Spíritus|21.94456|-79.07522|0
El Corojo|Sancti Spíritus|22.0096|-79.59659|0
El Corojo|Sancti Spíritus|21.71185|-79.57506|0
El Guajén|Sancti Spíritus|21.91983|-79.50663|0
El Guayo|Sancti Spíritus|21.96315|-79.01722|0
El Guineo|Sancti Spíritus|22.00125|-79.62144|0
El Ingenito|Sancti Spíritus|22.05823|-79.47208|0
El Juncal|Sancti Spíritus|22.02614|-79.50415|0
El Jíbaro|Sancti Spíritus|21.6902|-79.18816|0
El Lampiño|Sancti Spíritus|21.82139|-80.09881|0
El Lumbre|Sancti Spíritus|21.90351|-79.7726|0
El Macío|Sancti Spíritus|22.01258|-79.41182|0
El Maizal|Sancti Spíritus|21.74231|-79.66866|0
El Majá|Sancti Spíritus|21.9371|-79.25212|0
El Mamey|Sancti Spíritus|21.75|-79.41667|0
El Mamey|Sancti Spíritus|21.66889|-79.16889|0
El Mamey|Sancti Spíritus|21.80233|-79.63902|0
El Mamoncillo|Sancti Spíritus|21.98421|-79.56918|0
El Mango|Sancti Spíritus|22.26667|-78.98333|0
El Mango|Sancti Spíritus|22.00919|-79.71041|0
El Meso|Sancti Spíritus|21.98278|-79.17694|0
El Modelo|Sancti Spíritus|21.90098|-79.41676|0
El Molino|Sancti Spíritus|21.67891|-79.42772|0
El Mégano|Sancti Spíritus|21.62629|-79.54523|0
El Níspero|Sancti Spíritus|21.73333|-79.41667|0
El Oro|Sancti Spíritus|21.80566|-79.85443|0
El Palmar de Cagüeira|Sancti Spíritus|21.6938|-79.57452|0
El Pastoreo|Sancti Spíritus|22.22965|-79.03495|0""",
        """El Patio|Sancti Spíritus|21.77692|-79.17416|0
El Perico|Sancti Spíritus|21.94611|-79.09027|0
El Pinto|Sancti Spíritus|21.85069|-79.54608|0
El Plantel|Sancti Spíritus|22.03465|-79.31097|0
El Purial|Sancti Spíritus|22.27132|-79.31269|0
El Rigor|Sancti Spíritus|22.27222|-79.08972|0
El Rincón|Sancti Spíritus|22.01667|-79.45|0
El Rubio|Sancti Spíritus|21.96853|-79.21277|0
El Rubio|Sancti Spíritus|21.75|-79.4|0
El Río|Sancti Spíritus|22.23679|-79.00304|0
El Río|Sancti Spíritus|22.23882|-79.00217|0
El Salado|Sancti Spíritus|21.691|-79.52511|0
El Saltadero|Sancti Spíritus|22.03333|-79.25|0
El Segundo Seis|Sancti Spíritus|21.95329|-79.16338|0
El Sigual|Sancti Spíritus|21.64083|-79.11472|0
El Sijú|Sancti Spíritus|21.81667|-79.45|0
El Silencio|Sancti Spíritus|22.12129|-79.39585|0
El Silencio|Sancti Spíritus|21.84083|-79.45236|0
El Taje|Sancti Spíritus|21.78909|-79.82258|0
El Tamarindo|Sancti Spíritus|22.03721|-79.70303|0
El Terremoto|Sancti Spíritus|21.69548|-79.42332|0
El Toro|Sancti Spíritus|21.56972|-79.18778|0
El Trabuco|Sancti Spíritus|21.93972|-79.03601|0
El Tranque|Sancti Spíritus|22.23079|-79.27449|0
El Túnel|Sancti Spíritus|21.94989|-79.14811|0
El Vallecito|Sancti Spíritus|21.82891|-79.89509|0
El Volcán|Sancti Spíritus|22.29763|-79.17469|0
El Yigre|Sancti Spíritus|22.29961|-79.25609|0
El Ñame Uno|Sancti Spíritus|22.13008|-79.70781|0
Elcire Pérez|Sancti Spíritus|22.14969|-79.4193|0
Ensenada Las Coloradas|Sancti Spíritus|22.39617|-78.96129|0
Entronque Monte Grande|Sancti Spíritus|22.05656|-79.04289|0
Entronque de Guasimal|Sancti Spíritus|21.86577|-79.50419|0
Esperanza|Sancti Spíritus|21.88333|-79.35|0
Federación Nacional de Trabajadores Azucareros|Sancti Spíritus|21.82491|-79.84053|0
Felicito Rodríguez|Sancti Spíritus|22.21312|-79.03313|0
Fidel Claro|Sancti Spíritus|21.83914|-79.77876|0
Flor del Campo|Sancti Spíritus|21.72639|-79.59623|0
Fomento|Sancti Spíritus|22.10349|-79.71984|19991
Francisco Cabrera|Sancti Spíritus|22.08074|-79.27834|0
Gandarilla|Sancti Spíritus|22.08618|-79.34219|0
Gavilanes|Sancti Spíritus|21.93566|-79.6454|0
Gavilla|Sancti Spíritus|21.91667|-79.36667|0
Guadalupe|Sancti Spíritus|21.91247|-79.39374|0
Guainabo|Sancti Spíritus|22.33552|-79.28254|0
Guanal Alto|Sancti Spíritus|21.77492|-79.23823|0
Guano Alto|Sancti Spíritus|21.77492|-79.23823|0
Guano de Cana|Sancti Spíritus|22.13333|-79.05|0
Guarico|Sancti Spíritus|21.82457|-79.94219|0
Guasimal|Sancti Spíritus|21.74033|-79.46371|0
Guayabera|Sancti Spíritus|22.30238|-79.181|0
Guayacanes|Sancti Spíritus|21.68333|-79.63333|0
Guayacanes|Sancti Spíritus|21.71309|-79.64651|0
Guayos|Sancti Spíritus|22.04888|-79.46104|15000
Gurugú|Sancti Spíritus|21.74626|-79.52072|0
Guáimaro|Sancti Spíritus|21.8331|-79.80303|0
Gómez Toro|Sancti Spíritus|22.1102|-79.26167|0
Güinia de Soto|Sancti Spíritus|21.92592|-79.81474|0
Güira|Sancti Spíritus|21.76667|-79.65|0
Hatico|Sancti Spíritus|22.13674|-79.44109|0
Heriberto Orellanes|Sancti Spíritus|21.7309|-79.38253|0
Hernández|Sancti Spíritus|22.06667|-79.4|0
Hernández|Sancti Spíritus|21.98333|-79.38333|0
Hollada del Cedro|Sancti Spíritus|21.88694|-79.13111|0
Hoyo de Purial|Sancti Spíritus|21.92083|-79.58139|0
Hoyo de los Romanos|Sancti Spíritus|21.70806|-79.11|0
Iguará|Sancti Spíritus|21.98333|-79.18333|0
Iguará|Sancti Spíritus|22.20539|-79.25102|0
Irene|Sancti Spíritus|21.81667|-80.0|0
Itabo|Sancti Spíritus|22.20153|-79.30692|0
Itabo Viejo|Sancti Spíritus|22.25|-79.3|0
Iznaga|Sancti Spíritus|21.98333|-79.38333|0
Jarahueca|Sancti Spíritus|22.24001|-79.33241|0
Jarao|Sancti Spíritus|21.85225|-79.47337|0
Jatibonico|Sancti Spíritus|21.94332|-79.16745|19644
Jaubán|Sancti Spíritus|21.96667|-79.03333|0
Jicotea|Sancti Spíritus|22.2036|-79.28231|0
Jiménez|Sancti Spíritus|22.08063|-79.66095|0
Jobo Cinco|Sancti Spíritus|22.02384|-78.99636|0
Jobo Dulce|Sancti Spíritus|21.97343|-79.46708|0
Jobo Rosado|Sancti Spíritus|22.25414|-79.21079|0
Jobo Siete|Sancti Spíritus|22.04026|-78.99805|0
Jobo Tres|Sancti Spíritus|22.01291|-79.02113|0
Jobosí|Sancti Spíritus|22.15386|-79.1716|0
José Marín|Sancti Spíritus|21.98333|-79.53333|0
Joval|Sancti Spíritus|22.34528|-79.18722|0
Juan Benítez|Sancti Spíritus|21.99648|-79.12852|0
Juan Criollo|Sancti Spíritus|21.96667|-79.13333|0
Juan Criollo Tres|Sancti Spíritus|21.96809|-79.10522|0
Juan Francisco|Sancti Spíritus|22.32776|-79.33468|0
Juan González|Sancti Spíritus|22.07524|-79.56979|0
Juan Rodríguez|Sancti Spíritus|21.71455|-79.49598|0
Juan Torres|Sancti Spíritus|21.71619|-79.30285|0
Jubainicu|Sancti Spíritus|21.9|-79.44778|0
Julian Cuatro|Sancti Spíritus|21.97195|-79.03952|0
Juncalito|Sancti Spíritus|22.29594|-79.16353|0
Jíquima|Sancti Spíritus|22.02941|-79.7342|0
Jíquima de Peláez|Sancti Spíritus|22.14183|-79.37546|0
Júcaro|Sancti Spíritus|22.37532|-79.29012|0
La Amistad|Sancti Spíritus|22.01784|-79.61694|0
La Amistad|Sancti Spíritus|22.06081|-79.3471|0
La Angelina|Sancti Spíritus|21.86816|-79.17182|0
La Angostura|Sancti Spíritus|21.9|-79.71667|0
La Aurora|Sancti Spíritus|22.00208|-79.46366|0
La Barca|Sancti Spíritus|21.80442|-79.82117|0
La Bija|Sancti Spíritus|22.07377|-79.41856|0
La Bija|Sancti Spíritus|22.04677|-79.77301|0
La Bija|Sancti Spíritus|22.07362|-79.41766|0
La Boca|Sancti Spíritus|21.79749|-80.0339|0
La Bomba|Sancti Spíritus|22.25883|-79.22732|0
La Campana|Sancti Spíritus|22.0956|-79.64859|0
La Campana|Sancti Spíritus|21.89964|-79.49227|0
La Candelaria|Sancti Spíritus|21.74639|-79.40371|0
La Canoa Dos|Sancti Spíritus|22.21951|-79.04704|0
La Canoa Uno|Sancti Spíritus|22.2242|-79.05641|0
La Canoa Uno|Sancti Spíritus|22.22424|-79.0563|0
La Caoba|Sancti Spíritus|21.87597|-79.23379|0
La Caoba|Sancti Spíritus|22.01409|-79.60879|0
La Capitana|Sancti Spíritus|21.71602|-79.68252|0
La Caridad|Sancti Spíritus|22.16521|-79.6479|0
La Caridad|Sancti Spíritus|22.32696|-79.38653|0
La Ceiba|Sancti Spíritus|21.71083|-79.15778|0
La Ceiba|Sancti Spíritus|21.96647|-79.16619|0
La Ceiba Nueva|Sancti Spíritus|21.721|-79.1419|0
La Crisis|Sancti Spíritus|21.6375|-79.15778|0
La Cuchara|Sancti Spíritus|21.76749|-79.61238|0
La Cuchilla|Sancti Spíritus|22.25742|-79.22012|0
La Cuchilla|Sancti Spíritus|22.14372|-79.05085|0
La Cueva del Tranque|Sancti Spíritus|22.2407|-79.2713|0
La Curva de Alfredo|Sancti Spíritus|21.767|-80.0288|0
La Curva de Coca|Sancti Spíritus|22.01801|-79.09672|0
La Dalia|Sancti Spíritus|22.17345|-79.1597|0
La Eladia|Sancti Spíritus|22.2455|-79.18307|0
La Elisa|Sancti Spíritus|22.26943|-79.04427|0
La Ensenada|Sancti Spíritus|22.21028|-79.18389|0
La Ermita|Sancti Spíritus|21.85937|-79.86501|0
La Ermita|Sancti Spíritus|21.79789|-79.72309|0
La Escofina|Sancti Spíritus|21.93229|-79.79647|0
La Esperanza|Sancti Spíritus|22.01209|-78.9678|0
La Esperanza|Sancti Spíritus|22.03702|-79.44418|0
La Esperanza|Sancti Spíritus|21.85|-79.93333|0
La Estrella|Sancti Spíritus|22.03318|-79.13593|0
La Felicidad|Sancti Spíritus|21.88472|-79.20583|0
La Felicidad|Sancti Spíritus|21.96737|-79.97837|0
La Ferrolana Dos|Sancti Spíritus|21.80422|-79.31411|0
La Flora|Sancti Spíritus|22.31434|-79.24564|0
La Fortuna|Sancti Spíritus|22.1843|-79.30998|0
La Fragua|Sancti Spíritus|22.02045|-79.4628|0
La Garita|Sancti Spíritus|22.29573|-79.17222|0
La Gasolinera|Sancti Spíritus|22.31119|-79.21702|0
La Gloria|Sancti Spíritus|21.96979|-79.85665|0
La Gloria|Sancti Spíritus|22.11622|-79.73672|0
La Gloria|Sancti Spíritus|22.22283|-79.19224|0
La Gloria|Sancti Spíritus|22.10618|-79.16832|0
La Guanábana|Sancti Spíritus|22.05269|-79.72768|0
La Güira|Sancti Spíritus|21.79129|-79.64908|0
La Herradura|Sancti Spíritus|21.73907|-79.56263|0
La Hormiga|Sancti Spíritus|22.02206|-79.7057|0
La Jagua|Sancti Spíritus|22.11607|-79.16569|0
La Josefa|Sancti Spíritus|22.14342|-79.47585|0
La Junta|Sancti Spíritus|21.79458|-79.39472|0
La Jíquima|Sancti Spíritus|22.10568|-79.06967|0
La Larga|Sancti Spíritus|22.07894|-79.3727|0
La Legua|Sancti Spíritus|22.21234|-79.02856|0
La Loma|Sancti Spíritus|22.10555|-79.67449|0
La Loma|Sancti Spíritus|21.70887|-79.10982|0
La Luisa|Sancti Spíritus|21.88333|-79.86667|0
La Luz|Sancti Spíritus|22.18169|-79.18206|0
La Macuca|Sancti Spíritus|22.0745|-79.59664|0
La Magdalena|Sancti Spíritus|22.31806|-79.10361|0
La Maravilla|Sancti Spíritus|22.23556|-79.08944|0
La Margarita|Sancti Spíritus|21.99553|-79.25797|0
La Marquesita|Sancti Spíritus|21.93139|-79.30344|0
La Media Legua|Sancti Spíritus|21.77771|-79.98999|0
La Mulata|Sancti Spíritus|22.00133|-79.27788|0
La Nueva|Sancti Spíritus|22.06757|-79.33722|0
La Nueve|Sancti Spíritus|21.8718|-79.68669|0
La Onelia|Sancti Spíritus|22.25694|-79.03056|0
La Pachanga|Sancti Spíritus|22.1352|-79.4212|0
La Paloma|Sancti Spíritus|21.84155|-79.8118|0
La Papelera|Sancti Spíritus|21.83949|-79.8599|0
La Pastora|Sancti Spíritus|21.82302|-79.9849|0
La Pedrera|Sancti Spíritus|21.82676|-79.76348|0
La Pelada|Sancti Spíritus|22.08452|-79.4005|0
La Perra|Sancti Spíritus|21.8834|-79.26444|0
La Picadora|Sancti Spíritus|22.23607|-79.09678|0
La Pimienta|Sancti Spíritus|22.12449|-79.58042|0
La Pitilla|Sancti Spíritus|21.86667|-79.88333|0
La Popa|Sancti Spíritus|21.8|-79.98333|0
La Presa|Sancti Spíritus|22.25292|-78.98567|0
La Presa|Sancti Spíritus|21.9695|-79.27894|0
La Providencia|Sancti Spíritus|22.04041|-79.5442|0
La Prueba|Sancti Spíritus|22.05455|-79.4281|0
La Puya|Sancti Spíritus|22.05808|-79.29084|0
La Quinta|Sancti Spíritus|22.18724|-79.13072|0
La Rana|Sancti Spíritus|22.08498|-79.28961|0
La Redonda|Sancti Spíritus|21.76056|-79.90028|0
La Redonda|Sancti Spíritus|22.08898|-79.68349|0
La Rinconada|Sancti Spíritus|21.70077|-79.46445|0
La Rosa|Sancti Spíritus|21.96667|-79.38333|0
La Rosa de Mainicú|Sancti Spíritus|21.83333|-79.76667|0
La Rosita|Sancti Spíritus|22.01294|-79.21599|0
La Santa|Sancti Spíritus|21.69088|-79.44369|0
La Serafina|Sancti Spíritus|22.01667|-79.2|0
La Serafina|Sancti Spíritus|21.83333|-79.41667|0
La Sierpe|Sancti Spíritus|21.77166|-79.26775|16937
La Sierra|Sancti Spíritus|21.72583|-79.09528|0
La Torre de Iznaga|Sancti Spíritus|21.85|-79.86667|0
La Trinchera|Sancti Spíritus|21.9932|-79.46125|0
La Una|Sancti Spíritus|21.93552|-79.99313|0
La Unión Nueva|Sancti Spíritus|21.72223|-79.58289|0
La Unión Vieja|Sancti Spíritus|21.73149|-79.57657|0
La Vega|Sancti Spíritus|22.2|-79.41667|0
La Vega|Sancti Spíritus|21.95|-79.4|0
La Vega|Sancti Spíritus|21.79671|-79.18763|0
La Veguita|Sancti Spíritus|22.13476|-79.20264|0
La Veinte y Cuatro|Sancti Spíritus|21.89446|-79.6858|0
La Veintidós|Sancti Spíritus|21.85271|-79.6949|0
La Veintitrés|Sancti Spíritus|21.86855|-79.68125|0
La Veintiuno|Sancti Spíritus|21.83689|-79.67286|0
La Victoria|Sancti Spíritus|22.03824|-79.60868|0
La Vigía|Sancti Spíritus|21.97165|-79.31176|0
La Vigía|Sancti Spíritus|21.9039|-79.11967|0
La Yamagua|Sancti Spíritus|22.02154|-79.27326|0
La Yaya|Sancti Spíritus|22.16157|-79.48222|0
La Yaya|Sancti Spíritus|21.88604|-79.17288|0
La Yaya|Sancti Spíritus|22.12813|-79.6368|0
La Yuraguana|Sancti Spíritus|21.91667|-79.86667|0
La Zurrapa|Sancti Spíritus|22.04013|-79.41515|0
Laboriosidad|Sancti Spíritus|22.13333|-79.66667|0
Ladoro|Sancti Spíritus|21.85|-79.3|0
Lajitas|Sancti Spíritus|21.93361|-79.14612|0
Las Aromas|Sancti Spíritus|22.06748|-79.35529|0
Las Bocas|Sancti Spíritus|21.86667|-79.85|0
Las Bocas|Sancti Spíritus|21.78487|-79.437|0
Las Brujas|Sancti Spíritus|21.72163|-79.79448|0
Las Campanas|Sancti Spíritus|22.04299|-79.22146|0
Las Canas|Sancti Spíritus|21.91547|-79.46679|0
Las Caobillas|Sancti Spíritus|21.98333|-79.5|0
Las Charcas|Sancti Spíritus|21.93333|-79.16667|0
Las Cuabas|Sancti Spíritus|22.00215|-79.60549|0
Las Cuabas|Sancti Spíritus|22.00247|-79.60524|0
Las Cuevas|Sancti Spíritus|21.70715|-79.17583|0
Las Damas|Sancti Spíritus|21.82363|-79.58389|0
Las Damas Dos|Sancti Spíritus|22.09347|-79.40967|0
Las Damas Uno|Sancti Spíritus|22.08682|-79.41294|0
Las Damas Uno|Sancti Spíritus|22.08767|-79.41255|0
Las Delicias|Sancti Spíritus|22.16677|-79.06071|0
Las Delicias|Sancti Spíritus|22.09906|-79.73298|0
Las Delicias|Sancti Spíritus|21.91938|-79.4677|0
Las Estrellas|Sancti Spíritus|21.78157|-79.31092|0
Las Guásimas|Sancti Spíritus|21.70806|-79.41389|0
Las Juntas de Vendavales|Sancti Spíritus|21.8|-79.36667|0
Las Margaritas|Sancti Spíritus|21.7206|-79.12186|0
Las Marías|Sancti Spíritus|21.83333|-79.66667|0
Las Marías|Sancti Spíritus|22.27882|-79.31929|0
Las Mercedes|Sancti Spíritus|21.99565|-79.21053|0
Las Minas|Sancti Spíritus|22.18618|-79.36222|0
Las Minas|Sancti Spíritus|21.88333|-79.41667|0
Las Minas de Marín|Sancti Spíritus|21.88917|-79.47667|0
Las Noventa|Sancti Spíritus|22.32999|-79.03273|0
Las Nuevas|Sancti Spíritus|21.70601|-79.14953|0
Las Nuevas de Jobosí|Sancti Spíritus|22.17698|-79.20709|0
Las Piñas|Sancti Spíritus|21.98622|-79.88705|0
Las Tapias de Pedro Barba|Sancti Spíritus|22.1971|-79.42192|0
Las Tozas Nuevas|Sancti Spíritus|21.94692|-79.49433|0
Las Tozas Viejas|Sancti Spíritus|21.95106|-79.4892|0
Las Trampas|Sancti Spíritus|21.89026|-79.89424|0
Las Varas|Sancti Spíritus|22.06772|-79.30031|0
Las Villas|Sancti Spíritus|21.74109|-79.15416|0
Las Yayas|Sancti Spíritus|21.86188|-79.43488|0
Ledesma|Sancti Spíritus|21.88361|-79.22417|0
Lima|Sancti Spíritus|21.68167|-79.48056|0
Limones|Sancti Spíritus|21.85417|-79.08889|0
Limones|Sancti Spíritus|22.04417|-79.60077|0
Limones Cantero|Sancti Spíritus|21.94111|-79.87557|0
Limpio Abarcas|Sancti Spíritus|21.66865|-79.30891|0
Llanadas Abajo|Sancti Spíritus|22.22868|-79.14218|0
Llanadas Arriba|Sancti Spíritus|22.21518|-79.113|0
Loma Jagüey|Sancti Spíritus|22.21083|-79.27083|0
Loma del Perico|Sancti Spíritus|22.08889|-79.48799|0
Los Atabales|Sancti Spíritus|21.82289|-79.42525|0
Los Cerros|Sancti Spíritus|22.03391|-79.71054|0
Los Charcazos|Sancti Spíritus|22.01667|-79.18333|0
Los Cocos|Sancti Spíritus|22.1357|-79.54116|0
Los Cocos|Sancti Spíritus|21.86021|-79.71803|0
Los Cocos|Sancti Spíritus|22.34917|-79.0972|0
Los Cocos|Sancti Spíritus|21.69893|-79.41863|0
Los Elevados|Sancti Spíritus|21.83333|-79.81667|0
Los Ferreiros|Sancti Spíritus|21.70763|-79.15982|0
Los Indios|Sancti Spíritus|22.17882|-79.73845|0
Los Limpios|Sancti Spíritus|22.05412|-79.2796|0
Los Limpios|Sancti Spíritus|21.80542|-79.58366|0
Los Mamones|Sancti Spíritus|21.85|-79.41667|0
Los Mangos|Sancti Spíritus|22.12436|-79.532|0
Los Molinos|Sancti Spíritus|21.80742|-79.69345|0
Los Médicos|Sancti Spíritus|21.73999|-79.2593|0
Los Puriales|Sancti Spíritus|21.95138|-79.98187|0
Los Ramones|Sancti Spíritus|22.15561|-79.03543|0
Los Tamarindos|Sancti Spíritus|21.72444|-79.33111|0
Los Tamarindos|Sancti Spíritus|21.76675|-79.92822|0
Los Telles|Sancti Spíritus|22.21023|-79.10583|0
Los Tramojos|Sancti Spíritus|22.10619|-79.3604|0
Lotería|Sancti Spíritus|22.18923|-79.75459|0
Luis Díaz|Sancti Spíritus|22.01667|-79.56667|0
Luz María|Sancti Spíritus|22.03333|-79.63333|0
López Silvero|Sancti Spíritus|22.15792|-79.76812|0
Macaguabo|Sancti Spíritus|22.0068|-79.54015|0
Macaguabo|Sancti Spíritus|21.99501|-79.52532|0
Madrigal|Sancti Spíritus|22.0|-79.48333|0
Madrigal|Sancti Spíritus|21.98333|-79.13333|0
Magua|Sancti Spíritus|21.84728|-79.91102|0
Magua|Sancti Spíritus|21.84778|-79.91167|0
Mainicú|Sancti Spíritus|21.81677|-79.78302|0
Mainicú Dos|Sancti Spíritus|21.81271|-79.7695|0
Mainicú Uno|Sancti Spíritus|21.80444|-79.77303|0
Mamey Macho|Sancti Spíritus|22.23338|-79.28959|0
Manaca Iznaga|Sancti Spíritus|21.83985|-79.8667|0
Manaca Ranzola|Sancti Spíritus|21.99632|-79.65022|0
Manaca de Jobosí|Sancti Spíritus|22.11031|-79.23708|0
Manacal|Sancti Spíritus|22.25539|-79.21944|0
Manacas|Sancti Spíritus|22.0|-79.66667|0
Manacas|Sancti Spíritus|21.83333|-79.86667|0
Manacas|Sancti Spíritus|22.04989|-79.35538|0
Manacas de Iznaga|Sancti Spíritus|21.86667|-79.5|0
Managuaco|Sancti Spíritus|21.91962|-79.2822|0
Manaquitas|Sancti Spíritus|22.04145|-79.19564|0
Manaquitas|Sancti Spíritus|22.02858|-79.5498|0
Mangos Pelones|Sancti Spíritus|21.87634|-80.02161|0
Manguito|Sancti Spíritus|22.25972|-79.23028|0
Manigua de Jimenez|Sancti Spíritus|22.16925|-79.19601|0
Manuel Ascunce|Sancti Spíritus|21.92063|-79.8719|0
Manuel Brito Morales|Sancti Spíritus|22.25|-79.31667|0
Manuel Casas|Sancti Spíritus|21.60056|-79.255|0
Manuel Romero|Sancti Spíritus|21.74667|-79.11667|0
Manuel Sanguily|Sancti Spíritus|21.79393|-80.00178|0
Manzanillo|Sancti Spíritus|22.12401|-79.64857|0
Mapos|Sancti Spíritus|21.75|-79.31667|0
Mapos|Sancti Spíritus|21.68405|-79.43904|0
Marroquín|Sancti Spíritus|21.88333|-79.41667|0
María Luisa|Sancti Spíritus|21.82034|-79.29599|0
María Petronila|Sancti Spíritus|21.89857|-79.45011|0
María Teresa|Sancti Spíritus|22.03146|-79.6277|0
Marín|Sancti Spíritus|21.825|-79.84056|0
Mayabuna|Sancti Spíritus|21.75404|-79.51394|0
Mayabuna|Sancti Spíritus|21.71578|-79.47839|0
Mayaguara|Sancti Spíritus|21.89815|-79.85555|0
Mayajigua|Sancti Spíritus|22.24346|-79.07056|0
Megano|Sancti Spíritus|21.61667|-79.56667|0
Melgarejo|Sancti Spíritus|22.30248|-79.33304|0
Melones Dos|Sancti Spíritus|21.91725|-79.08775|0
Mendoza|Sancti Spíritus|22.0069|-79.52242|0
Meneses|Sancti Spíritus|22.25495|-79.26281|0
Meyer|Sancti Spíritus|21.92535|-79.80957|0
Meyer|Sancti Spíritus|21.91667|-79.81667|0
Meyer|Sancti Spíritus|21.92526|-79.80969|0
Minas Abajo|Sancti Spíritus|22.18727|-79.36577|0
Minas Arriba|Sancti Spíritus|22.18369|-79.3567|0
Miramar|Sancti Spíritus|21.81767|-80.02674|0
Miranda|Sancti Spíritus|22.28333|-79.33333|0
Montalvo|Sancti Spíritus|22.28808|-79.15746|0
Monte|Sancti Spíritus|21.83222|-79.18722|0
Monte Fresco|Sancti Spíritus|21.88222|-79.39944|0
Monte Oscuro|Sancti Spíritus|22.07587|-79.30977|0
Montería|Sancti Spíritus|21.76642|-79.51986|0
Morales|Sancti Spíritus|21.85|-79.85|0
Mota|Sancti Spíritus|22.02637|-79.61359|0
Moza|Sancti Spíritus|21.95|-79.41667|0
Mártires de Neiva|Sancti Spíritus|22.10092|-79.46497|0
Máximo Gómez|Sancti Spíritus|22.25237|-79.10236|0
Mérida|Sancti Spíritus|22.19081|-79.20552|0
Nacimiento de los Dos Ríos|Sancti Spíritus|22.23556|-79.22972|0
Naranjito|Sancti Spíritus|21.91667|-79.8|0
Narcisa|Sancti Spíritus|22.34176|-79.24604|0
Natividad|Sancti Spíritus|21.66361|-79.4681|0
Navarro|Sancti Spíritus|21.98333|-79.48333|0
Nave del Purial|Sancti Spíritus|22.10191|-79.53645|0
Neiva|Sancti Spíritus|22.10473|-79.44588|0
Noel Sancho|Sancti Spíritus|22.06347|-79.54235|0
Nueva Cuba|Sancti Spíritus|22.04764|-79.54797|0
Nueva María|Sancti Spíritus|22.23917|-79.21806|0
Nueva Unión|Sancti Spíritus|22.01604|-79.70079|0
Nueve Hermanos|Sancti Spíritus|22.07369|-79.53051|0
Obdulio Morales|Sancti Spíritus|22.34204|-79.2476|0
Ojo de Agua|Sancti Spíritus|21.99506|-79.23222|0
Ojo de Agua|Sancti Spíritus|21.75|-79.81667|0
Ojo de Agua|Sancti Spíritus|22.24075|-79.1675|0
Ojo de Agua|Sancti Spíritus|22.05382|-79.05386|0
Oliva|Sancti Spíritus|21.85|-79.86667|0
Oliverio Marín|Sancti Spíritus|21.77242|-79.85237|0
Orlando Díaz|Sancti Spíritus|22.01315|-79.26939|0
Pablo Pérez|Sancti Spíritus|21.96784|-79.12637|0
Palma Sola|Sancti Spíritus|22.18861|-79.03917|0
Palmarejo|Sancti Spíritus|21.8165|-79.75293|0
Palmarito|Sancti Spíritus|22.19806|-79.18083|0
Palmarito|Sancti Spíritus|21.79955|-79.79851|0
Palmera|Sancti Spíritus|21.75222|-79.1825|0
Palo Alto|Sancti Spíritus|21.60972|-78.97194|0
Palo Negro|Sancti Spíritus|21.73493|-79.5462|0
Palo Viejo|Sancti Spíritus|21.91648|-79.91087|0
Papayas|Sancti Spíritus|21.85|-79.4|0
Paredes|Sancti Spíritus|21.81547|-79.4624|0
Pascasio|Sancti Spíritus|21.75334|-79.48425|0
Paso Real|Sancti Spíritus|21.85|-79.81667|0
Paso Viejo|Sancti Spíritus|21.65|-79.16667|0
Patrocinia|Sancti Spíritus|21.8|-79.73333|0
Pedrero|Sancti Spíritus|22.00049|-79.66728|0
Pedro Martín|Sancti Spíritus|21.70018|-79.15242|0
Pedro María Rodríguez|Sancti Spíritus|22.18582|-79.22514|0
Pelayo|Sancti Spíritus|21.90375|-79.24136|0
Pelayo|Sancti Spíritus|21.86975|-79.22304|0
Peralejo|Sancti Spíritus|21.70143|-79.32005|0
Peralta|Sancti Spíritus|21.95|-79.55|0
Perdigón|Sancti Spíritus|21.93333|-79.48333|0
Perea|Sancti Spíritus|22.16173|-79.08928|0
Petronila|Sancti Spíritus|21.86262|-79.47884|0
Piedra Blanca|Sancti Spíritus|21.81667|-79.98333|0
Piedra Gorda|Sancti Spíritus|22.08874|-79.72322|0
Piedra Prieta|Sancti Spíritus|22.27369|-79.13446|0
Piloto|Sancti Spíritus|21.76508|-79.27194|0
Pinto|Sancti Spíritus|21.85085|-79.30669|0
Pitajones|Sancti Spíritus|21.86858|-79.715|0
Piti Fajardo|Sancti Spíritus|21.8119|-80.02755|0
Piñero|Sancti Spíritus|22.19168|-79.26989|0
Platero|Sancti Spíritus|22.3974|-79.38725|0
Playa Tayabacoa|Sancti Spíritus|21.68406|-79.64039|0
Playanico|Sancti Spíritus|22.05|-79.75|0
Playuelas|Sancti Spíritus|21.9|-79.26667|0
Plátano Negro|Sancti Spíritus|22.06667|-79.0|0
Pojabito|Sancti Spíritus|21.75817|-79.59269|0
Pojabo|Sancti Spíritus|21.74481|-79.57625|0
Polo Viejo|Sancti Spíritus|21.9158|-79.91085|0
Polo Viejo|Sancti Spíritus|21.91648|-79.91087|0
Portada Prieta|Sancti Spíritus|22.03273|-79.33772|0
Potrerillo|Sancti Spíritus|22.18692|-79.44853|0
Poza Redonda|Sancti Spíritus|22.17357|-79.63859|0
Pozo Azul|Sancti Spíritus|22.04221|-79.31627|0
Pozo Blas|Sancti Spíritus|22.07979|-79.54338|0
Pozo Colorado|Sancti Spíritus|22.16404|-79.27561|0
Pozo Colorado|Sancti Spíritus|21.79724|-79.61797|0
Pozo Manacal|Sancti Spíritus|22.18417|-79.08694|0
Presa ESBEC|Sancti Spíritus|21.80816|-79.34045|0
Primero de Mayo|Sancti Spíritus|22.0183|-79.20754|0
Provicional Setenta|Sancti Spíritus|22.07227|-79.40968|0
Pueblo Nuevo|Sancti Spíritus|21.93333|-79.4|0
Pueblo Nuevo|Sancti Spíritus|21.67073|-79.47283|0
Pueblo Nuevo|Sancti Spíritus|22.0839|-79.62053|0
Puerto Escondido|Sancti Spíritus|21.81667|-79.38333|0
Punta de Diamante|Sancti Spíritus|22.11096|-79.51971|0
Punta de Diamante|Sancti Spíritus|22.19875|-79.75717|0
Punta de Diamantes|Sancti Spíritus|22.03415|-79.50608|0
Punta de Judas|Sancti Spíritus|22.37879|-78.99828|0
Purialito|Sancti Spíritus|21.97463|-79.08844|0
Quemadito|Sancti Spíritus|22.10609|-79.66042|0
Quemadito|Sancti Spíritus|22.16825|-79.28669|0
Quemadito Viejo|Sancti Spíritus|22.10372|-79.66272|0
Quemados Jobosí|Sancti Spíritus|22.11667|-79.21667|0
Rafael|Sancti Spíritus|22.13333|-79.03333|0
Rafael Alfonso|Sancti Spíritus|22.02813|-79.7524|0
Rafael Ramírez|Sancti Spíritus|21.85529|-79.72399|0
Ramón Alto|Sancti Spíritus|21.87904|-79.30308|0
Realengo Palma|Sancti Spíritus|21.8|-79.3|0
Reforma Seis|Sancti Spíritus|22.00288|-78.96732|0
Reforma Tres|Sancti Spíritus|21.99884|-79.00252|0
Reforma Uno|Sancti Spíritus|21.9972|-79.02451|0
Remate de Adriano|Sancti Spíritus|22.16748|-79.30551|0
Remate de las Vueltas|Sancti Spíritus|22.13333|-79.31667|0
Roberto Rivas|Sancti Spíritus|21.8307|-79.14614|0
Rollete|Sancti Spíritus|21.97175|-79.15046|0
Rosa de Cancio|Sancti Spíritus|22.19485|-79.35095|0
Rosario|Sancti Spíritus|22.09279|-79.70179|0
Rubio|Sancti Spíritus|21.99583|-79.23028|0
Río Ancho|Sancti Spíritus|21.78333|-79.53333|0
Río Cañas|Sancti Spíritus|21.80987|-80.03644|0
Río de Ay|Sancti Spíritus|21.855|-79.85722|0
Sabana de Ciego Banao|Sancti Spíritus|21.54167|-79.58056|0
Sabanas Nuevas|Sancti Spíritus|21.71614|-79.39919|0
Sabanas de Caimiabo|Sancti Spíritus|21.7|-79.31667|0
Sabanilla|Sancti Spíritus|21.81667|-79.91667|0
Salida|Sancti Spíritus|21.98472|-79.19806|0
Salsipuedes|Sancti Spíritus|22.11667|-79.38333|0
Saltadero|Sancti Spíritus|22.13135|-79.41205|0
Saltadero|Sancti Spíritus|22.13004|-79.41132|0
San Agustín|Sancti Spíritus|22.28944|-79.14167|0
San Agustín|Sancti Spíritus|21.93333|-79.41667|0
San Agustín|Sancti Spíritus|21.9072|-79.51468|0
San Andrés|Sancti Spíritus|21.78265|-79.38177|0
San Carlos|Sancti Spíritus|21.75|-79.38333|0
San Carlos|Sancti Spíritus|21.79308|-79.92404|0
San Carlos|Sancti Spíritus|21.78746|-79.27553|0
San Carlos del Quemado|Sancti Spíritus|21.85|-79.76667|0
San Chidrian|Sancti Spíritus|21.72508|-79.68033|0
San Cristóbal|Sancti Spíritus|22.30472|-79.19972|0
San Esteban|Sancti Spíritus|22.02259|-79.3158|0
San Felipe|Sancti Spíritus|22.06788|-79.01129|0
San Fernando|Sancti Spíritus|21.96667|-79.01667|0
San Fernando|Sancti Spíritus|21.66364|-79.44892|0
San Francisco|Sancti Spíritus|21.91483|-79.79|0
San Galillo|Sancti Spíritus|22.05|-79.05|0
San Isidro|Sancti Spíritus|22.17306|-79.20778|0
San Isidro|Sancti Spíritus|21.9|-79.43333|0
San Jacinto|Sancti Spíritus|21.87183|-79.25615|0
San Jerónimo|Sancti Spíritus|22.05|-79.03333|0
San Joaquín|Sancti Spíritus|22.05766|-79.03644|0
San José|Sancti Spíritus|22.25167|-79.24278|0
San José|Sancti Spíritus|22.15|-79.01667|0
San José|Sancti Spíritus|22.19907|-79.25724|0
San José de Las Cañas|Sancti Spíritus|21.78333|-79.88333|0
San José de las Minas|Sancti Spíritus|21.9334|-79.41606|0
San José de las Nuevas|Sancti Spíritus|22.1775|-79.22056|0
San José de los Mangos|Sancti Spíritus|21.89583|-79.38044|0
San José del Lago|Sancti Spíritus|22.22861|-79.07167|0
San Juan|Sancti Spíritus|21.98749|-79.2377|0
San Juan|Sancti Spíritus|21.78128|-79.47067|0
San Juan de Letrán|Sancti Spíritus|21.87519|-79.95988|0
San Lorenzo|Sancti Spíritus|22.16169|-79.58328|0
San Luis|Sancti Spíritus|22.21803|-79.4617|0
San Manuel|Sancti Spíritus|21.95477|-79.22972|0
San Manuel|Sancti Spíritus|21.70396|-79.11959|0
San Marcos|Sancti Spíritus|22.11966|-79.09273|0
San Marcos|Sancti Spíritus|22.11965|-79.09278|0
San Marcos|Sancti Spíritus|22.0483|-79.59515|0
San Miguel|Sancti Spíritus|22.01667|-79.2|0
San Nicolás|Sancti Spíritus|22.17667|-79.20167|0
San Nicolás|Sancti Spíritus|22.2125|-79.2063|0
San Pablo|Sancti Spíritus|22.23139|-79.2025|0
San Pablo|Sancti Spíritus|21.80683|-79.53858|0
San Pedro|Sancti Spíritus|22.25389|-79.07694|0
San Pedro|Sancti Spíritus|21.75018|-79.76745|0
San Pedro|Sancti Spíritus|21.94069|-79.02246|0
San Rafael|Sancti Spíritus|22.03333|-79.38333|0
San Rafael|Sancti Spíritus|22.04684|-79.4711|0
Sancti Spíritus|Sancti Spíritus|21.93429|-79.4398|127069
Santa Ana|Sancti Spíritus|22.00064|-79.17524|0
Santa Clara|Sancti Spíritus|21.80184|-79.23378|0
Santa Cruz|Sancti Spíritus|22.35474|-79.32157|0
Santa Cruz|Sancti Spíritus|22.01056|-79.48917|0
Santa Gertrudis|Sancti Spíritus|21.83028|-79.24167|0
Santa Inés|Sancti Spíritus|22.11557|-79.68962|0
Santa Isabel|Sancti Spíritus|21.85|-79.78333|0
Santa Juana|Sancti Spíritus|21.73847|-79.30603|0
Santa Julia|Sancti Spíritus|22.02717|-79.23212|0
Santa Luciana|Sancti Spíritus|21.83737|-79.30151|0
Santa Lucía|Sancti Spíritus|22.0536|-79.57586|0
Santa Magdalena|Sancti Spíritus|21.80037|-79.19233|0
Santa María|Sancti Spíritus|21.87248|-79.29198|0
Santa Mauricia|Sancti Spíritus|22.04744|-79.35973|0
Santa Mónica|Sancti Spíritus|21.72477|-79.22617|0
Santa Rosa|Sancti Spíritus|21.83333|-79.98333|0
Santa Rosa|Sancti Spíritus|22.38744|-79.36794|0
Santa Rosa|Sancti Spíritus|21.85607|-79.18439|0
Santa Rosa|Sancti Spíritus|21.71645|-79.20926|0
Santa Rosa|Sancti Spíritus|21.92831|-79.61771|0
Santa Rosa|Sancti Spíritus|22.04507|-79.23896|0
Santa Rosa|Sancti Spíritus|22.0232|-79.7131|0
Santa Rosa Prida|Sancti Spíritus|22.39361|-79.36917|0
Santa Rosalía de Ciego Caballo|Sancti Spíritus|21.85361|-79.2225|0
Santa Teresa|Sancti Spíritus|22.23333|-79.26667|0
Santa Teresa|Sancti Spíritus|22.03472|-78.98806|0
Santana|Sancti Spíritus|21.75167|-79.21858|0
Santiago Escobar|Sancti Spíritus|21.77966|-79.95282|0
Santo Domingo|Sancti Spíritus|22.13333|-79.46667|0
Santo Tomás de Lajita|Sancti Spíritus|21.95|-79.13333|0
Seibabo|Sancti Spíritus|22.37243|-79.33695|0
Seibabo|Sancti Spíritus|22.00307|-79.8611|0
Sergio González|Sancti Spíritus|21.9447|-79.30349|0
Sexta Cumbre|Sancti Spíritus|22.06781|-79.41358|0
Siboney|Sancti Spíritus|22.28227|-79.14923|0
Sierpe Vieja|Sancti Spíritus|21.75682|-79.24733|0
Sierra Alta|Sancti Spíritus|22.01259|-79.75647|0
Siguaguaco|Sancti Spíritus|21.74222|-79.19389|0
Siguaney|Sancti Spíritus|21.99823|-79.30515|0
Silvestre Rodríguez|Sancti Spíritus|21.95|-79.48333|0
Sipiabo|Sancti Spíritus|22.00929|-79.68366|0
Sopimpa|Sancti Spíritus|22.01328|-79.783|0
Subiaurri|Sancti Spíritus|21.60111|-79.14139|0
Sucesores Guillermo Marín|Sancti Spíritus|21.98333|-79.53333|0
Sumidero|Sancti Spíritus|22.06645|-79.66889|0
Suárez|Sancti Spíritus|22.25127|-79.07042|0
Taguasco|Sancti Spíritus|22.00275|-79.26415|0
Tayabacoa|Sancti Spíritus|21.7|-79.6|0
Tayabacoa|Sancti Spíritus|21.70143|-79.51026|0
Tejar Madrigal|Sancti Spíritus|21.98848|-79.42632|0
Teval|Sancti Spíritus|21.98333|-79.46667|0
Toma de Agua|Sancti Spíritus|21.77643|-79.57291|0
Topes de Collantes|Sancti Spíritus|21.91412|-80.01543|9729
Torrijo|Sancti Spíritus|21.69329|-79.1839|0
Tramojos Dos|Sancti Spíritus|22.12458|-79.36903|0
Trece de Marzo|Sancti Spíritus|22.06173|-79.58652|0
Tres Guanos|Sancti Spíritus|22.12422|-79.21923|0
Tres Palmas|Sancti Spíritus|22.07659|-79.40333|0
Tres Palmas|Sancti Spíritus|21.9568|-79.99901|0
Trilladera|Sancti Spíritus|21.94634|-79.05858|0
Trilladeras|Sancti Spíritus|21.9148|-79.13541|0
Trinidad|Sancti Spíritus|21.79956|-79.98349|60206
Tuinucú|Sancti Spíritus|22.00032|-79.41605|0
Tunas de Zaza|Sancti Spíritus|21.63381|-79.55068|0
Valle Azul|Sancti Spíritus|21.90392|-79.11957|0
Valle Caonao|Sancti Spíritus|22.20444|-79.335|0
Vallejo|Sancti Spíritus|21.69414|-79.48998|0
Vanguardia Socialista|Sancti Spíritus|21.78328|-79.48971|0
Vega Grande|Sancti Spíritus|21.93124|-79.3474|0
Vega Mariana|Sancti Spíritus|21.9|-79.81667|0
Vega Nicolasa|Sancti Spíritus|21.9|-79.8|0
Vega de las Vueltas|Sancti Spíritus|21.67553|-79.16927|0
Vega del Paso|Sancti Spíritus|22.17896|-79.42909|0
Vegas Grandes|Sancti Spíritus|21.90056|-80.00792|0
Vegas de Zaza|Sancti Spíritus|22.20714|-79.45354|0
Vegas del Río|Sancti Spíritus|21.73111|-79.38333|0
Veguita|Sancti Spíritus|21.84361|-79.56959|0
Veintiséis de Julio|Sancti Spíritus|21.83489|-79.16804|0
Veintiséis de Julio|Sancti Spíritus|21.74379|-79.35496|0
Venceremos|Sancti Spíritus|21.71038|-79.45468|0
Venegas|Sancti Spíritus|21.78333|-79.98333|0
Venegas|Sancti Spíritus|22.16613|-79.14412|0
Vereda del Bejuco|Sancti Spíritus|22.05986|-79.70752|0
Vergara|Sancti Spíritus|22.01667|-79.43333|0
Vergara|Sancti Spíritus|22.32859|-79.26234|0
Vicentica|Sancti Spíritus|22.06628|-79.73837|0
Victoria de Angola|Sancti Spíritus|22.05702|-79.45524|0
Victoria de Girón|Sancti Spíritus|21.98895|-79.86262|0
Victoria de Girón|Sancti Spíritus|22.04463|-79.7228|0
Villa Tera|Sancti Spíritus|22.06667|-79.51667|0
Virama|Sancti Spíritus|21.88333|-79.8|0
Virama|Sancti Spíritus|21.85|-79.81667|0
Vista Alegre|Sancti Spíritus|22.05685|-79.27615|0
Vista Hermosa|Sancti Spíritus|21.93495|-79.52949|0
Vitoria|Sancti Spíritus|22.34221|-79.22007|0
Yabunal|Sancti Spíritus|21.85716|-79.34545|0
Yagua|Sancti Spíritus|21.74741|-79.44454|0
Yaguajay|Sancti Spíritus|22.32693|-79.23687|42218
Yaguaramas|Sancti Spíritus|21.76516|-79.72972|0
Yagüey Abajo|Sancti Spíritus|22.42093|-79.40072|0
Yamagua|Sancti Spíritus|22.04427|-79.56377|0
Zaza Gorda|Sancti Spíritus|22.17183|-79.43994|0
Zaza del Medio|Sancti Spíritus|21.99707|-79.36678|8667
Zorrilla|Sancti Spíritus|22.08906|-79.55293|0
las Villas, Antigua Provincia|Sancti Spíritus|22.16562|-79.47021|0
Álvaro Barba|Sancti Spíritus|21.87677|-79.54407|0
Abajo|Santiago de Cuba|20.16167|-75.49|0
Abisinia|Santiago de Cuba|20.24498|-75.87745|0
Adelaida|Santiago de Cuba|20.16361|-75.6625|0
Africana|Santiago de Cuba|20.0|-75.58333|0
Aguacate|Santiago de Cuba|20.125|-75.6325|0
Aguacate|Santiago de Cuba|20.22349|-76.11081|0
Aguacate|Santiago de Cuba|19.98662|-76.06136|0
Alambre|Santiago de Cuba|20.23503|-75.94415|0
Aldrich|Santiago de Cuba|20.27205|-75.8418|0
Almeida|Santiago de Cuba|20.31786|-75.80454|0
Almendral|Santiago de Cuba|19.97251|-76.58087|0
Altagracia|Santiago de Cuba|20.36667|-76.16667|0
Alto Songo|Santiago de Cuba|20.17008|-75.70483|0
Alto de Maibio|Santiago de Cuba|20.2883|-75.97984|0
Alto de Villalón|Santiago de Cuba|20.0702|-75.71342|0
Alto de la Gloria|Santiago de Cuba|20.22579|-76.04163|0
Alto de la Guayaba|Santiago de Cuba|20.18761|-75.69419|0
Alto de la Juba|Santiago de Cuba|20.20234|-76.32903|0
Alto de la Julia|Santiago de Cuba|19.96812|-75.58394|0
Alto del Cedro|Santiago de Cuba|20.33977|-76.34382|0
Alto del Mango|Santiago de Cuba|20.1349|-76.29512|0
Altos de Ventas|Santiago de Cuba|20.34752|-76.23448|0
Amarito|Santiago de Cuba|20.13333|-76.18333|0
Amelia|Santiago de Cuba|20.38333|-75.66667|0
América|Santiago de Cuba|19.9375|-75.59222|0
América Libre|Santiago de Cuba|20.2944|-76.23577|0
Anacahuita|Santiago de Cuba|20.31122|-76.27855|0
Anacahuíta|Santiago de Cuba|20.20845|-75.86747|0
Andrés Vaillant|Santiago de Cuba|20.3|-75.96667|0
Angolita|Santiago de Cuba|20.17969|-75.69457|0
Antonio Maceo|Santiago de Cuba|19.98028|-75.84417|0
Armonía|Santiago de Cuba|20.34589|-76.12899|0
Arroyito Abajo|Santiago de Cuba|20.12684|-75.76923|0
Arroyito Arriba|Santiago de Cuba|20.11175|-75.77948|0
Arroyo Blanco|Santiago de Cuba|20.18972|-75.75389|0
Arroyo Blanco|Santiago de Cuba|20.42859|-76.05775|0
Arroyo Blanco|Santiago de Cuba|20.23073|-76.07602|0
Arroyo Blanco|Santiago de Cuba|20.23143|-76.0731|0
Arroyo Blanco de Uvera|Santiago de Cuba|20.4283|-76.06419|0
Arroyo Llano|Santiago de Cuba|20.01307|-76.37239|0
Arroyo Rico|Santiago de Cuba|20.14995|-76.21349|0
Arroyo Rico|Santiago de Cuba|20.14973|-76.21324|0
Arroyo de Agua|Santiago de Cuba|20.14804|-75.78811|0
Arroyo del Medio|Santiago de Cuba|20.39542|-75.43387|0
Arroyón|Santiago de Cuba|20.14643|-76.37094|0
Artime|Santiago de Cuba|19.98667|-75.92306|0
Aserradero|Santiago de Cuba|19.99383|-76.14431|0
Aterrizaje|Santiago de Cuba|20.24212|-76.0265|0
Australia|Santiago de Cuba|20.19444|-75.56944|0
Australia|Santiago de Cuba|20.10639|-75.53222|0
Auza|Santiago de Cuba|20.26667|-75.88333|0
Ave María|Santiago de Cuba|20.31089|-75.83621|0
Avilio Castro|Santiago de Cuba|20.10747|-75.53165|0
Avispero|Santiago de Cuba|19.95496|-76.61282|0
Babujal|Santiago de Cuba|19.96959|-76.62544|0
Bacajagua|Santiago de Cuba|19.92185|-75.63513|0
Baconao|Santiago de Cuba|19.91098|-75.44878|0
Bagui|Santiago de Cuba|20.37003|-76.23684|0
Bahía Larga|Santiago de Cuba|19.98313|-76.31238|0
Baire|Santiago de Cuba|20.30967|-76.33562|0
Baire Santo|Santiago de Cuba|20.34561|-76.25268|0
Baltazar|Santiago de Cuba|20.18333|-76.13333|0
Bamba|Santiago de Cuba|20.22625|-75.98035|0
Banabacoa|Santiago de Cuba|20.26288|-75.77769|0
Banabacoa|Santiago de Cuba|20.25|-75.8|0
Baracaldo|Santiago de Cuba|20.30807|-75.91981|0
Baracoíta|Santiago de Cuba|20.14594|-76.32362|0
Barajagua|Santiago de Cuba|20.10605|-75.71704|0
Barrabás|Santiago de Cuba|20.16111|-75.56583|0
Barranca|Santiago de Cuba|20.39612|-76.016|0
Barranca Uno|Santiago de Cuba|20.39716|-76.01647|0
Barrio Alejo|Santiago de Cuba|20.2174|-76.1092|0
Barrio Corea|Santiago de Cuba|20.0976|-75.76103|0
Barrio Nuevo|Santiago de Cuba|20.184|-76.13959|0
Barrio Obrero|Santiago de Cuba|20.34809|-76.27327|0
Bayamita|Santiago de Cuba|19.95411|-76.50438|0
Bayate|Santiago de Cuba|20.37226|-75.92957|0
Bebé|Santiago de Cuba|20.28333|-75.73333|0
Bella Elisa|Santiago de Cuba|20.28497|-75.74648|0
Bella Pluma|Santiago de Cuba|19.93534|-76.80769|0
Bella Vista|Santiago de Cuba|19.94876|-75.62783|0
Bellaire|Santiago de Cuba|20.12684|-76.00797|0
Bellavista|Santiago de Cuba|20.06667|-76.1|0
Belleza|Santiago de Cuba|20.16312|-75.60457|0
Berraco|Santiago de Cuba|19.90429|-75.57499|0
Bijagual|Santiago de Cuba|20.23333|-76.25|0
Blanco|Santiago de Cuba|19.97639|-75.86167|0
Blanquizal|Santiago de Cuba|20.31085|-75.71571|0
Boca Dos Ríos|Santiago de Cuba|19.97119|-76.09482|0
Boca Manaca|Santiago de Cuba|19.93465|-76.91579|0
Boca de Caobas|Santiago de Cuba|20.42933|-75.63692|0
Boca de Mícara|Santiago de Cuba|20.42998|-75.55312|0
Boca de Naranjo|Santiago de Cuba|20.27435|-76.00562|0
Bonete|Santiago de Cuba|20.06722|-75.76556|0
Boniatico|Santiago de Cuba|20.13361|-75.77778|0
Boniato|Santiago de Cuba|20.13139|-75.7925|0
Boniato|Santiago de Cuba|20.08027|-75.80378|0
Bosque|Santiago de Cuba|20.27325|-76.03648|0
Bravo|Santiago de Cuba|20.04889|-75.49361|0
Brazo Escondido|Santiago de Cuba|20.10023|-76.27909|0
Briseida|Santiago de Cuba|20.36667|-75.66667|0
Brujo Cochiquera|Santiago de Cuba|19.98765|-75.72595|0
Brujo Matadero|Santiago de Cuba|19.98901|-75.7335|0
Brujo UNECA|Santiago de Cuba|19.98024|-75.73949|0
Bruno|Santiago de Cuba|19.9653|-76.81705|0
Bruñí|Santiago de Cuba|20.37744|-75.69702|0
Buenavista|Santiago de Cuba|20.03917|-75.95306|0
Buey Cabón|Santiago de Cuba|19.97322|-75.97122|0
Bungo Campesino|Santiago de Cuba|20.41007|-76.248|0
Bárbara|Santiago de Cuba|20.03333|-75.53333|0
Bío|Santiago de Cuba|20.46667|-75.98333|0
Cabaña Dos|Santiago de Cuba|20.12563|-75.45308|0
Cabañas|Santiago de Cuba|19.97182|-75.91474|0
Cabrera|Santiago de Cuba|20.26667|-75.95|0
Caguama|Santiago de Cuba|19.95761|-76.95892|0
Caimanes|Santiago de Cuba|19.94682|-77.00169|0
Caimeta|Santiago de Cuba|20.36667|-76.2|0
Caimitón|Santiago de Cuba|20.1958|-76.33219|0
Calderón|Santiago de Cuba|20.26275|-76.02971|0
Calentura|Santiago de Cuba|19.97114|-76.42412|0
Caletón Blanco|Santiago de Cuba|19.96626|-76.06095|0
Caletón Dos|Santiago de Cuba|19.9685|-76.04626|0
California Arriba|Santiago de Cuba|20.23401|-75.63962|0
California Centro|Santiago de Cuba|20.24216|-75.6397|0
Camagüey|Santiago de Cuba|20.3|-76.05|0
Camaroncito|Santiago de Cuba|19.99029|-76.91024|0
Cambulita|Santiago de Cuba|20.11065|-76.36196|0
Cambute|Santiago de Cuba|20.16964|-76.14787|0
Campo Rico|Santiago de Cuba|20.0854|-76.18476|0
Campo Rico|Santiago de Cuba|20.02284|-75.52449|0
Canales|Santiago de Cuba|20.40953|-75.70012|0
Candelaria|Santiago de Cuba|20.10914|-76.14393|0
Candonga|Santiago de Cuba|20.27771|-76.04354|0
Caney del Sitio|Santiago de Cuba|20.19352|-76.05714|0
Caoba|Santiago de Cuba|20.40577|-75.63918|0
Capitán de España|Santiago de Cuba|20.21741|-75.8893|0
Caridad|Santiago de Cuba|20.09417|-75.94222|0
Caridad de Casanova|Santiago de Cuba|20.25519|-76.00367|0
Caridad de Maroto|Santiago de Cuba|20.22694|-75.82583|0
Carmelié|Santiago de Cuba|20.33724|-76.04821|0
Carmen Rosa Trescientos Cinco|Santiago de Cuba|20.21835|-75.5264|0
Carmen Rosa Trescientos Cuatro|Santiago de Cuba|20.22243|-75.50754|0
Cascajal|Santiago de Cuba|20.40939|-76.18526|0
Cascajito de Tilita|Santiago de Cuba|20.24888|-76.22557|0
Cassasa|Santiago de Cuba|20.36667|-75.98333|0
Castillo|Santiago de Cuba|19.96678|-75.46283|0
Cativar|Santiago de Cuba|19.99146|-76.19742|0
Cazonal|Santiago de Cuba|19.88889|-75.4786|0
Cañadones|Santiago de Cuba|20.20917|-76.03559|0
Cañizo|Santiago de Cuba|19.96594|-76.0379|0
Cañones|Santiago de Cuba|19.98659|-75.91141|0
Cañones|Santiago de Cuba|19.98972|-75.9125|0
Ceiba|Santiago de Cuba|20.20064|-76.15601|0
Ceiba de García|Santiago de Cuba|20.3321|-76.16755|0
Ceja de Limones|Santiago de Cuba|20.42357|-75.71693|0
Cerca de Piedra|Santiago de Cuba|20.065|-75.8575|0
Chalía|Santiago de Cuba|19.95003|-75.53981|0
Chamarreta|Santiago de Cuba|20.37347|-75.75351|0
Charco Mono|Santiago de Cuba|20.08664|-76.00183|0
Charco Redondo Arriba|Santiago de Cuba|20.24262|-76.38402|0
Charles|Santiago de Cuba|19.94454|-76.71062|0
Chelio|Santiago de Cuba|20.2248|-76.00611|0
Chicharrones|Santiago de Cuba|20.00333|-75.83333|0
Chicharrones|Santiago de Cuba|19.9881|-75.64695|0
Chile|Santiago de Cuba|20.25662|-75.88218|0
Chivirico|Santiago de Cuba|19.97397|-76.40968|0
Chorrerón|Santiago de Cuba|20.17887|-76.08926|0
Chupadores|Santiago de Cuba|20.2601|-76.3867|0
Cinco Reales|Santiago de Cuba|19.98333|-75.86667|0
Cintra de Margot|Santiago de Cuba|20.42541|-75.39091|0
Ciudamar|Santiago de Cuba|19.97428|-75.86839|0
Cocal|Santiago de Cuba|20.08167|-75.82722|0
Coco Solo|Santiago de Cuba|20.18273|-76.18045|0
Cojímar|Santiago de Cuba|19.97395|-76.1046|0
Colás|Santiago de Cuba|20.54965|-76.01729|0
Comecará|Santiago de Cuba|20.20097|-76.24857|0
Comunidad Artistica El Oasis|Santiago de Cuba|19.95766|-75.68499|0
Concepción|Santiago de Cuba|20.43651|-75.44642|0
Concepción|Santiago de Cuba|20.19333|-75.97944|0
Concordia|Santiago de Cuba|19.96907|-75.66361|0
Consecuencia|Santiago de Cuba|20.25|-75.7|0
Consejo Popular Quince|Santiago de Cuba|20.16689|-75.78297|0
Constancia|Santiago de Cuba|20.17835|-75.51518|0
Contramaestre|Santiago de Cuba|20.29884|-76.24499|70438
Corea|Santiago de Cuba|20.5|-75.48333|0
Corral del Río|Santiago de Cuba|19.94964|-76.75414|0
Cristina|Santiago de Cuba|20.15056|-75.8225|0
Cristo|Santiago de Cuba|20.03944|-75.78333|0
Cruce Lajas|Santiago de Cuba|20.28244|-76.18594|0
Cruce Prieto|Santiago de Cuba|20.17762|-76.23507|0
Cruce Ratonera|Santiago de Cuba|20.30696|-76.30043|0
Cruce de Sevilla|Santiago de Cuba|19.98521|-76.3418|0
Cruce de los Baños|Santiago de Cuba|20.15402|-76.25636|0
Crucero de Majaguabo|Santiago de Cuba|20.25986|-75.87723|0
Cruz de Bolaño|Santiago de Cuba|20.28375|-75.62102|0
Cuaba|Santiago de Cuba|20.05389|-75.80972|0
Cuabitas|Santiago de Cuba|20.06333|-75.8075|0
Cuatro Caminos|Santiago de Cuba|20.11667|-76.08333|0
Cuatro Caminos|Santiago de Cuba|20.13165|-75.58563|0
Cuatro Caminos|Santiago de Cuba|19.90781|-75.48762|0
Cuatro Caminos|Santiago de Cuba|20.37916|-76.14861|0
Cuatro Veredas|Santiago de Cuba|20.27903|-76.36544|0
Cuatro de Cabaña|Santiago de Cuba|20.11361|-75.45085|0
Cubano Búlgara|Santiago de Cuba|20.47405|-75.99431|0
Cujabo|Santiago de Cuba|20.11053|-75.69204|0
Dagame|Santiago de Cuba|20.22889|-75.86417|0
Damajayabo|Santiago de Cuba|19.94136|-75.66141|0
Delicias|Santiago de Cuba|20.06667|-76.1|0
Descanso Abajo|Santiago de Cuba|20.26481|-76.10665|0
Deseada|Santiago de Cuba|20.08333|-75.53333|0
Distrito José Martí|Santiago de Cuba|20.04583|-75.85056|0
Doncella|Santiago de Cuba|20.3|-76.23333|0
Dos Amantes|Santiago de Cuba|20.21667|-75.63333|0
Dos Amigos|Santiago de Cuba|20.10111|-75.59611|0
Dos Bocas|Santiago de Cuba|20.09278|-75.76806|0
Dos Caminos de San Luis|Santiago de Cuba|20.1836|-75.78843|0
Dos Héroes|Santiago de Cuba|20.19923|-75.72076|0
Dos Moya|Santiago de Cuba|19.97069|-75.70413|0
Dos Palmas|Santiago de Cuba|20.12249|-76.06872|0
Dos Ríos|Santiago de Cuba|20.24333|-76.00028|0
Ducoreaux|Santiago de Cuba|20.04037|-75.78401|0
Dulce Nombre|Santiago de Cuba|20.26272|-75.67298|0
El Aceite|Santiago de Cuba|20.06861|-75.73806|0
El Aguacate|Santiago de Cuba|20.08711|-75.48734|0
El Ají|Santiago de Cuba|20.28333|-76.31667|0
El Ají|Santiago de Cuba|20.40556|-75.73259|0
El Ají|Santiago de Cuba|19.99874|-76.36745|0
El Ají|Santiago de Cuba|20.29645|-75.49558|0
El Alambre|Santiago de Cuba|20.23122|-75.95035|0
El Alto de Loreto|Santiago de Cuba|20.16133|-75.45104|0
El Arpón|Santiago de Cuba|20.36223|-75.62519|0
El Avispero|Santiago de Cuba|20.35072|-75.61711|0
El Bejuco|Santiago de Cuba|20.39249|-76.11471|0
El Bocaje|Santiago de Cuba|20.25682|-76.0487|0
El Brujo|Santiago de Cuba|19.99422|-75.72871|0
El Caney|Santiago de Cuba|20.05688|-75.77178|0
El Carmen|Santiago de Cuba|20.09107|-75.6785|0
El Carmen|Santiago de Cuba|19.98601|-75.93099|0
El Carmen|Santiago de Cuba|19.99|-75.92556|0
El Carpintero|Santiago de Cuba|19.997|-75.69425|0
El Carril|Santiago de Cuba|20.28108|-76.3636|0
El Caseria|Santiago de Cuba|20.38498|-76.09048|0
El Caserio|Santiago de Cuba|20.39904|-76.14407|0
El Castillito|Santiago de Cuba|20.06533|-75.86649|0
El Catorce|Santiago de Cuba|20.41329|-75.93509|0
El Cañón|Santiago de Cuba|20.10758|-75.79377|0
El Chorro|Santiago de Cuba|20.14515|-76.23761|0
El Cobre|Santiago de Cuba|20.05045|-75.94656|4768
El Cocalito|Santiago de Cuba|20.20201|-75.97067|0
El Codillo|Santiago de Cuba|20.02638|-76.42842|0
El Comandante|Santiago de Cuba|20.51197|-76.02249|0
El Corralón|Santiago de Cuba|20.20439|-75.65019|0
El Cristal|Santiago de Cuba|20.06988|-76.10479|0
El Cristal|Santiago de Cuba|20.42527|-75.51168|0
El Cristo|Santiago de Cuba|20.1151|-75.75017|0
El Crucero|Santiago de Cuba|19.95861|-75.68583|0
El Cuarenta y Tres|Santiago de Cuba|20.42425|-75.95696|0
El Cuarenta y Uno|Santiago de Cuba|20.33661|-75.87915|0
El Cuatro de Oriente|Santiago de Cuba|20.32508|-76.08974|0
El Cuero|Santiago de Cuba|19.96109|-76.02237|0
El Cuero|Santiago de Cuba|19.97529|-75.49137|0
El Cuero Arriba|Santiago de Cuba|19.98152|-75.4895|0
El Cupey|Santiago de Cuba|19.92795|-75.59889|0
El Cupey|Santiago de Cuba|19.92833|-75.60139|0
El Delirio|Santiago de Cuba|19.99633|-75.66891|0
El Depósito|Santiago de Cuba|20.17912|-75.56483|0
El Descanso|Santiago de Cuba|20.35|-76.25|0
El Desierto|Santiago de Cuba|20.03195|-75.6174|0
El Dian|Santiago de Cuba|19.9368|-76.83809|0
El Diez y Nueve|Santiago de Cuba|20.44889|-75.94685|0
El Doctor|Santiago de Cuba|20.14793|-75.46825|0
El Escandel|Santiago de Cuba|20.07619|-75.72419|0
El Estribo|Santiago de Cuba|20.16953|-75.69053|0
El Francés|Santiago de Cuba|19.99702|-76.22395|0
El Francés|Santiago de Cuba|19.91889|-75.46641|0
El Guaniquical|Santiago de Cuba|19.9191|-75.49221|0
El Guineo|Santiago de Cuba|20.2485|-76.26438|0
El Hormiguero|Santiago de Cuba|20.14087|-75.78594|0
El Hoyo|Santiago de Cuba|20.01804|-76.50172|0
El Iris|Santiago de Cuba|20.36461|-75.66678|0
El Jagual|Santiago de Cuba|20.17604|-76.12473|0
El Jobón|Santiago de Cuba|20.11667|-76.33333|0
El Jubal|Santiago de Cuba|19.98556|-76.87139|0
El Júcaro|Santiago de Cuba|22.35|-78.93333|0
El Júcaro|Santiago de Cuba|20.35685|-75.85881|0
El Lomón|Santiago de Cuba|20.11909|-76.33784|0
El Lucero|Santiago de Cuba|20.1|-76.2|0
El Macho|Santiago de Cuba|19.88935|-77.01092|0
El Macio Arriba|Santiago de Cuba|20.01574|-76.27793|0
El Macucho|Santiago de Cuba|20.09187|-76.14666|0
El Madrugón|Santiago de Cuba|19.99415|-76.34955|0
El Majá|Santiago de Cuba|19.96188|-76.66554|0
El Mamey|Santiago de Cuba|20.15194|-75.90139|0
El Manguito|Santiago de Cuba|20.18467|-75.64262|0
El Manguito|Santiago de Cuba|20.15135|-76.18737|0
El Maniel|Santiago de Cuba|20.16914|-75.99042|0
El Maniel|Santiago de Cuba|20.05255|-75.99062|0
El Manzano|Santiago de Cuba|20.26516|-75.81478|0
El Manzano|Santiago de Cuba|20.40086|-75.62494|0
El Marañón|Santiago de Cuba|19.97103|-76.38882|0
El Martillo|Santiago de Cuba|20.27326|-75.59404|0
El Mazo|Santiago de Cuba|19.99106|-76.29571|0
El Mijial|Santiago de Cuba|20.34152|-75.84734|0
El Mijial|Santiago de Cuba|20.15163|-75.65721|0
El Molino|Santiago de Cuba|20.33333|-76.0|0
El Molino|Santiago de Cuba|20.2717|-76.17173|0
El Muerto|Santiago de Cuba|19.94242|-76.78004|0
El Muerto|Santiago de Cuba|20.215|-75.97369|0
El Naranjal|Santiago de Cuba|19.97179|-76.92111|0
El Naranjo|Santiago de Cuba|19.9548|-76.82522|0
El Naranjo|Santiago de Cuba|20.26695|-76.20269|0
El Noventa y Cinco|Santiago de Cuba|20.45706|-76.0561|0
El Ocho|Santiago de Cuba|20.39338|-75.89377|0
El Ocuje|Santiago de Cuba|19.97244|-76.37965|0
El Once|Santiago de Cuba|20.38822|-75.92176|0
El Oro|Santiago de Cuba|20.06667|-75.7|0
El Oro Arriba|Santiago de Cuba|20.06424|-76.3487|0
El Pajuil|Santiago de Cuba|20.06627|-75.91344|0
El Pajón|Santiago de Cuba|20.03082|-76.01158|0
El Palenque Dos|Santiago de Cuba|19.98301|-75.73552|0
El Palmar|Santiago de Cuba|19.91972|-75.48363|0
El Papayo|Santiago de Cuba|19.96862|-76.45956|0
El Paraná|Santiago de Cuba|20.23444|-76.20044|0
El Paraná|Santiago de Cuba|20.18285|-75.95618|0
El Paraíso|Santiago de Cuba|20.17858|-75.93647|0
El Paraíso|Santiago de Cuba|19.98504|-76.18349|0
El Paraíso Uno|Santiago de Cuba|20.42167|-75.68963|0
El Pavón|Santiago de Cuba|20.17994|-75.62036|0
El Perú|Santiago de Cuba|20.13529|-75.95891|0
El Pilar|Santiago de Cuba|20.22139|-75.97227|0
El Pilón|Santiago de Cuba|20.09526|-76.14542|0
El Pilón|Santiago de Cuba|20.34307|-75.50603|0
El Pilón|Santiago de Cuba|20.17646|-76.30066|0
El Pilón y Palmar|Santiago de Cuba|20.09417|-75.69556|0
El Pinto|Santiago de Cuba|20.35878|-76.0226|0
El Plan|Santiago de Cuba|20.39218|-76.13667|0
El Pozo|Santiago de Cuba|20.25423|-75.90827|0
El Pozón|Santiago de Cuba|20.27741|-76.36778|0
El Progreso|Santiago de Cuba|20.32899|-76.34299|0
El Progreso|Santiago de Cuba|19.95275|-76.5761|0
El Puerco|Santiago de Cuba|20.38893|-75.51706|0
El Puerto|Santiago de Cuba|20.38976|-75.51644|0
El Punto|Santiago de Cuba|20.16667|-76.3|0
El Púlpito|Santiago de Cuba|20.41437|-75.6065|0
El Quemado|Santiago de Cuba|20.13295|-75.708|0
El Quince|Santiago de Cuba|20.41695|-75.93771|0
El Rajón|Santiago de Cuba|20.03042|-76.37446|0
El Ramón de las Yaguas|Santiago de Cuba|20.04252|-75.51943|0
El Refugio|Santiago de Cuba|19.97212|-75.70032|0
El Reposo|Santiago de Cuba|20.11667|-76.01384|0
El Rincón|Santiago de Cuba|20.31934|-76.31005|0
El Rongo|Santiago de Cuba|20.10464|-75.8452|0
El Rosario|Santiago de Cuba|20.19961|-75.91108|0
El Ruiseñor|Santiago de Cuba|20.42827|-76.13151|0
El Salado|Santiago de Cuba|20.01138|-75.76821|0
El Salado|Santiago de Cuba|20.38518|-76.21572|0
El Saltón|Santiago de Cuba|20.15|-76.3|0
El Salvial|Santiago de Cuba|19.89885|-77.02835|0
El Sardinero|Santiago de Cuba|19.95972|-75.7825|0
El Silencio|Santiago de Cuba|20.22553|-75.66781|0
El Sitio|Santiago de Cuba|20.19174|-76.02557|0
El Sitio|Santiago de Cuba|19.97306|-75.8325|0
El Sitio|Santiago de Cuba|20.3505|-76.20781|0
El Sitio de Cabañas|Santiago de Cuba|20.10221|-75.45131|0
El Socorro|Santiago de Cuba|20.17234|-75.67573|0
El Sopapo|Santiago de Cuba|20.23218|-75.74672|0
El Sur|Santiago de Cuba|20.14512|-76.19502|0
El Tablón|Santiago de Cuba|20.14383|-75.86216|0
El Tamarindo|Santiago de Cuba|20.23436|-76.06292|0
El Tetuán|Santiago de Cuba|20.17186|-75.91337|0
El Tetuán|Santiago de Cuba|20.17175|-75.91365|0
El Tití|Santiago de Cuba|20.3412|-76.1698|0
El Treinta y Seis|Santiago de Cuba|20.36142|-75.8897|0
El Treinta y Siete|Santiago de Cuba|20.35916|-75.8771|0
El Triunfo|Santiago de Cuba|20.25302|-75.6625|0
El Turquino|Santiago de Cuba|20.04642|-75.96941|0
El Vaillant|Santiago de Cuba|20.25969|-75.59474|0
El Veintidós de Miranda|Santiago de Cuba|20.46328|-75.92049|0
El Venado|Santiago de Cuba|20.35007|-75.92197|0
El Venado|Santiago de Cuba|20.26763|-75.63621|0
El Vergel|Santiago de Cuba|20.38393|-75.67583|0
El Verraco|Santiago de Cuba|19.9077|-75.57523|0
El Viso|Santiago de Cuba|20.05611|-75.76694|0
El Vivero|Santiago de Cuba|20.18452|-75.77528|0
El Way de Mella|Santiago de Cuba|20.39125|-75.89347|0
Ensenada Cuatro|Santiago de Cuba|20.33666|-75.61555|0
Entronque de Ti Arriba|Santiago de Cuba|20.12466|-75.62565|0
Escuadra|Santiago de Cuba|20.3|-76.28333|0
Espartillo|Santiago de Cuba|20.00386|-75.91239|0
Esperanza|Santiago de Cuba|20.15|-75.65|0
Esperanza|Santiago de Cuba|20.08528|-75.52917|0
Faxa|Santiago de Cuba|20.26512|-76.00418|0
Felicidad|Santiago de Cuba|20.0659|-75.59322|0
Ferrando|Santiago de Cuba|20.54014|-76.0028|0
Filé|Santiago de Cuba|20.15162|-76.28225|0
Finca Juan Lien|Santiago de Cuba|20.09904|-75.75745|0
Firmeza|Santiago de Cuba|19.97641|-75.68091|0
Flor de Cuba|Santiago de Cuba|20.2|-75.63333|0
Florida Blanca|Santiago de Cuba|20.33333|-75.71667|0
Fray Juan|Santiago de Cuba|20.3|-76.18333|0
Fray Juan|Santiago de Cuba|20.33067|-76.16608|0
Goacainabón|Santiago de Cuba|19.96278|-75.98389|0
Godoy|Santiago de Cuba|20.18333|-76.2|0
Gomera|Santiago de Cuba|20.05782|-75.89944|0
Gota Blanca|Santiago de Cuba|20.16384|-76.04911|0
Grande|Santiago de Cuba|19.97865|-76.49125|0
Granja Siboney|Santiago de Cuba|19.97758|-75.71283|0
Guamaro|Santiago de Cuba|20.00369|-75.96826|0
Guamá Abajo|Santiago de Cuba|19.97072|-76.4391|0
Guana|Santiago de Cuba|19.97869|-75.5257|0
Guaninao|Santiago de Cuba|20.30045|-76.18343|0
Guaninao|Santiago de Cuba|20.31108|-76.11591|0
Guayabal|Santiago de Cuba|20.32305|-76.24029|0
Guayabero|Santiago de Cuba|20.43333|-76.03333|0
Guayacanes|Santiago de Cuba|20.39488|-76.17889|0
Guayacanes|Santiago de Cuba|20.38331|-76.18081|0
Guineo Morado|Santiago de Cuba|20.12251|-75.83696|0
Guásimas|Santiago de Cuba|20.1|-76.15|0
Güines|Santiago de Cuba|20.21667|-76.26667|0
Hacienda|Santiago de Cuba|20.10266|-75.51024|0
Haití Chiquito|Santiago de Cuba|20.06963|-76.28807|0
Hatillo|Santiago de Cuba|20.17216|-75.95765|0
Haveco|Santiago de Cuba|20.27595|-75.96651|0
Hechavarría|Santiago de Cuba|20.21694|-75.77982|0
Henriete|Santiago de Cuba|20.08694|-75.52417|0
Hicacal|Santiago de Cuba|19.98833|-76.13456|0
Hicotea|Santiago de Cuba|20.11792|-76.02981|0
Hongolosongo|Santiago de Cuba|20.06185|-76.0171|0
Humanidad|Santiago de Cuba|20.0356|-75.62892|0
Irijoa|Santiago de Cuba|20.22948|-76.10228|0
Jabuco Cuatro|Santiago de Cuba|20.35739|-76.06521|0
Jabuco Dos|Santiago de Cuba|20.35076|-76.06732|0
Jagua|Santiago de Cuba|20.36667|-75.91667|0
Jagua|Santiago de Cuba|20.33796|-75.7753|0
Jagüey Blanco|Santiago de Cuba|20.3992|-76.1839|0
Jagüey de Baire|Santiago de Cuba|20.29328|-76.31023|0
Jagüeyes|Santiago de Cuba|20.4664|-75.48063|0
Janate|Santiago de Cuba|20.21737|-75.88908|0
Jarahueca|Santiago de Cuba|20.27628|-75.58078|0
Jarahueca|Santiago de Cuba|20.27429|-75.5838|0
Jarahueca Arriba|Santiago de Cuba|20.25|-75.53333|0
Jesús María|Santiago de Cuba|20.10056|-75.81361|0
Jobo de Martí|Santiago de Cuba|20.365|-76.21205|0
Joturito|Santiago de Cuba|20.36732|-75.72314|0
Juan Barón|Santiago de Cuba|20.2515|-76.09582|0
Juan Díaz|Santiago de Cuba|20.29867|-75.61242|0
Juan González|Santiago de Cuba|19.96325|-75.99125|0
Juan Martínez|Santiago de Cuba|19.99625|-76.23567|0
Juan Mulato|Santiago de Cuba|20.40611|-75.69076|0
Jucarito|Santiago de Cuba|19.97958|-75.88071|0
Jun Llent|Santiago de Cuba|20.15201|-75.77059|0
Junco|Santiago de Cuba|20.36014|-75.99058|0
Juraguá|Santiago de Cuba|19.93698|-75.67109|0
Jutinicú|Santiago de Cuba|20.20323|-75.73182|0
La Abundancia|Santiago de Cuba|20.24282|-75.74211|0
La Abundancia|Santiago de Cuba|20.00865|-76.13524|0
La Aduana|Santiago de Cuba|20.24654|-76.08719|0
La Aguada|Santiago de Cuba|20.20151|-76.3226|0
La Aguada|Santiago de Cuba|20.10158|-75.47501|0
La Aguadita|Santiago de Cuba|20.25366|-76.20338|0
La Alcarraza|Santiago de Cuba|20.03593|-76.45624|0
La Alegría|Santiago de Cuba|20.37201|-76.16563|0
La Algarroba|Santiago de Cuba|20.26373|-75.92934|0
La Altagracia|Santiago de Cuba|19.96845|-75.54004|0
La Andrea|Santiago de Cuba|20.52908|-76.00829|0
La Angelita|Santiago de Cuba|20.32026|-75.77667|0
La Anita|Santiago de Cuba|19.98644|-75.54656|0
La Anita|Santiago de Cuba|20.04067|-76.29675|0
La Araña|Santiago de Cuba|20.18097|-75.74762|0
La Aurora|Santiago de Cuba|20.08333|-76.06667|0
La Ayúa|Santiago de Cuba|20.3|-75.45|0
La Ayúa|Santiago de Cuba|20.28333|-75.46667|0
La Ayúa|Santiago de Cuba|20.27893|-75.81656|0
La Begonia|Santiago de Cuba|20.04641|-75.74829|0
La Bruja|Santiago de Cuba|19.95087|-76.7286|0
La Bruja Arriba|Santiago de Cuba|19.9887|-76.72466|0
La Calabaza|Santiago de Cuba|20.34847|-75.56969|0
La Cambula|Santiago de Cuba|20.09934|-76.36572|0""",
        """La Campana|Santiago de Cuba|20.04306|-75.75889|0
La Campana|Santiago de Cuba|20.22335|-76.263|0
La Candelaria|Santiago de Cuba|19.99805|-75.5066|0
La Cantera|Santiago de Cuba|20.38753|-75.88131|0
La Caoba|Santiago de Cuba|20.06788|-75.88393|0
La Caoba|Santiago de Cuba|20.33116|-75.70265|0
La Caoba|Santiago de Cuba|20.33333|-75.70417|0
La Caoba|Santiago de Cuba|20.14487|-76.09362|0
La Caridad|Santiago de Cuba|20.16667|-75.58333|0
La Caridad|Santiago de Cuba|20.33333|-75.7|0
La Caridad|Santiago de Cuba|19.96661|-75.68945|0
La Caridad de Oriente|Santiago de Cuba|20.33805|-76.08403|0
La Caridad de San Luis|Santiago de Cuba|20.20254|-75.85042|0
La Caridad del Cobre|Santiago de Cuba|20.06226|-75.84376|0
La Carolina|Santiago de Cuba|19.9977|-75.5597|0
La Carolina|Santiago de Cuba|20.27477|-76.22565|0
La Carolina|Santiago de Cuba|20.23834|-75.77622|0
La Caña|Santiago de Cuba|20.38051|-75.80075|0
La Cañandonga|Santiago de Cuba|20.42222|-75.50568|0
La Cecilia|Santiago de Cuba|20.16676|-76.12256|0
La Cecilia|Santiago de Cuba|20.04863|-75.49256|0
La Ceiba|Santiago de Cuba|20.26096|-75.78923|0
La Ceiba|Santiago de Cuba|19.95293|-76.52916|0
La Ceiba|Santiago de Cuba|20.17675|-76.33342|0
La Ceiba|Santiago de Cuba|20.20652|-75.49616|0
La Clarita|Santiago de Cuba|20.10973|-76.0057|0
La Clementina|Santiago de Cuba|20.10801|-75.53184|0
La Conchita|Santiago de Cuba|19.9744|-76.71184|0
La Cuaba|Santiago de Cuba|19.97174|-76.03505|0
La Cubana|Santiago de Cuba|20.05449|-76.14513|0
La Cubana|Santiago de Cuba|20.19046|-75.75333|0
La Cuquita|Santiago de Cuba|19.95404|-76.54519|0
La Curia|Santiago de Cuba|20.11502|-75.86579|0
La Curía|Santiago de Cuba|20.18102|-75.99843|0
La Delicia|Santiago de Cuba|20.35|-75.93333|0
La Dolorita|Santiago de Cuba|20.13333|-75.6|0
La EBIR|Santiago de Cuba|20.32104|-76.2951|0
La Emilia|Santiago de Cuba|20.05252|-76.09433|0
La Ensenada|Santiago de Cuba|20.35124|-75.61718|0
La Ensenada|Santiago de Cuba|20.33661|-75.61555|0
La Escondida|Santiago de Cuba|20.33184|-75.74848|0
La Esperanza|Santiago de Cuba|20.08975|-75.66396|0
La Estrella|Santiago de Cuba|20.0575|-76.19667|0
La Estrella|Santiago de Cuba|20.11426|-75.86511|0
La Faja|Santiago de Cuba|20.41711|-76.1414|0
La Fama|Santiago de Cuba|20.26667|-75.73333|0
La Felita de Trujillo|Santiago de Cuba|20.23667|-75.52069|0
La Forestal|Santiago de Cuba|20.06929|-75.85222|0
La Fortuna|Santiago de Cuba|19.96681|-76.55484|0
La Fosforera|Santiago de Cuba|20.22861|-75.89472|0
La Francia|Santiago de Cuba|19.97928|-76.54165|0
La Fuente|Santiago de Cuba|20.39688|-75.73476|0
La Galleta|Santiago de Cuba|20.09056|-75.52528|0
La Gloria|Santiago de Cuba|20.34046|-75.82458|0
La Gloria|Santiago de Cuba|20.06972|-75.80472|0
La Gloria|Santiago de Cuba|20.36472|-76.09245|0
La Gloria|Santiago de Cuba|20.25185|-76.28956|0
La Graciana|Santiago de Cuba|20.29039|-76.27642|0
La Gran Piedra|Santiago de Cuba|20.01047|-75.62329|0
La Gran Vía|Santiago de Cuba|20.26921|-75.93707|0
La Guadalupe|Santiago de Cuba|20.14083|-75.88361|0
La Guadalupe|Santiago de Cuba|20.07401|-76.12797|0
La Guinea|Santiago de Cuba|20.37547|-75.62429|0
La Guinea|Santiago de Cuba|19.9467|-75.59626|0
La Güira|Santiago de Cuba|20.21375|-76.1961|0
La Güira|Santiago de Cuba|19.93781|-75.62762|0
La Güira|Santiago de Cuba|20.27099|-75.54949|0
La Güira Uno|Santiago de Cuba|20.26169|-75.55047|0
La Hormiga|Santiago de Cuba|20.41667|-75.65|0
La Huaca|Santiago de Cuba|20.30162|-75.77745|0
La Isabelita|Santiago de Cuba|20.15632|-75.64706|0
La Isabelita|Santiago de Cuba|20.33974|-75.49473|0
La Jabilla|Santiago de Cuba|20.25689|-75.60838|0
La Jibarera|Santiago de Cuba|20.15|-76.3|0
La Jibarera|Santiago de Cuba|20.12092|-76.29174|0
La Josefina|Santiago de Cuba|20.04351|-75.4889|0
La Josefina|Santiago de Cuba|20.17873|-75.46589|0
La Juba|Santiago de Cuba|20.06949|-75.52305|0
La Lagunita|Santiago de Cuba|19.98215|-76.3799|0
La Lata Museo|Santiago de Cuba|20.10226|-76.24714|0
La Leonor|Santiago de Cuba|20.06667|-75.7|0
La Leonor|Santiago de Cuba|20.2094|-75.78206|0
La Llorona|Santiago de Cuba|20.3707|-75.55321|0
La Lombriz|Santiago de Cuba|20.28043|-75.59206|0
La Lucia|Santiago de Cuba|20.07876|-75.57701|0
La Luisa|Santiago de Cuba|20.24083|-75.97472|0
La Luisa|Santiago de Cuba|20.36544|-75.48387|0
La Luz|Santiago de Cuba|20.13769|-75.84776|0
La Línea|Santiago de Cuba|20.01743|-75.89925|0
La Maestrica|Santiago de Cuba|20.05907|-76.3739|0
La Magdalena|Santiago de Cuba|19.903|-76.95706|0
La Magdalena|Santiago de Cuba|19.97767|-75.52532|0
La Magdalena|Santiago de Cuba|20.02913|-76.35541|0
La Manaca|Santiago de Cuba|20.31694|-75.78875|0
La Mandarina Arriba|Santiago de Cuba|20.13975|-76.27|0
La Mantonia|Santiago de Cuba|20.28472|-76.19516|0
La Margarita|Santiago de Cuba|20.15233|-76.16653|0
La Marsella|Santiago de Cuba|20.06147|-76.18202|0
La Marsellesa|Santiago de Cuba|20.07643|-76.11315|0
La Matilde|Santiago de Cuba|20.09913|-76.10092|0
La Maya|Santiago de Cuba|20.16816|-75.64488|0
La Mejorana|Santiago de Cuba|20.21789|-75.76521|0
La Micaela|Santiago de Cuba|20.16154|-75.49019|0
La Montería|Santiago de Cuba|20.37418|-76.22438|0
La Mula|Santiago de Cuba|19.94635|-76.75119|0
La Nueva Era|Santiago de Cuba|20.17595|-75.58345|0
La Otilia|Santiago de Cuba|20.37471|-76.25496|0
La Palmita|Santiago de Cuba|20.26667|-76.2|0
La Palmita|Santiago de Cuba|19.90182|-76.93123|0
La Palmita|Santiago de Cuba|20.17387|-75.49946|0
La Panchita|Santiago de Cuba|20.19472|-75.89972|0
La Pedrera|Santiago de Cuba|20.15624|-75.97816|0
La Pedrera|Santiago de Cuba|20.4056|-75.55627|0
La Peluda|Santiago de Cuba|20.31667|-75.8|0
La Pepilla|Santiago de Cuba|20.14527|-76.00457|0
La Perla|Santiago de Cuba|20.15232|-75.46725|0
La Perla|Santiago de Cuba|20.31183|-76.03853|0
La Picada|Santiago de Cuba|20.29794|-75.86671|0
La Piedra|Santiago de Cuba|20.20723|-76.38785|0
La Pimienta|Santiago de Cuba|19.99186|-75.50436|0
La Pimienta|Santiago de Cuba|20.18267|-76.39459|0
La Pintadilla|Santiago de Cuba|20.22056|-76.30842|0
La Plata|Santiago de Cuba|19.92161|-76.89888|0
La Polina|Santiago de Cuba|20.07463|-76.12215|0
La Poza|Santiago de Cuba|20.17415|-76.33173|0
La Prudencia|Santiago de Cuba|20.09023|-75.5029|0
La Prueba|Santiago de Cuba|20.26625|-75.65545|0
La Punta|Santiago de Cuba|19.94241|-75.63773|0
La Punta|Santiago de Cuba|19.97726|-76.74158|0
La Puya|Santiago de Cuba|20.19442|-76.37764|0
La Quinta|Santiago de Cuba|20.05|-75.86667|0
La Raspadura|Santiago de Cuba|20.26667|-76.21667|0
La Ratonera|Santiago de Cuba|20.30558|-76.29477|0
La Redonda|Santiago de Cuba|20.00881|-75.75371|0
La Redondita|Santiago de Cuba|20.01406|-75.7551|0
La Región|Santiago de Cuba|20.43333|-75.48333|0
La Reinosa|Santiago de Cuba|20.00238|-75.91428|0
La Reinosa|Santiago de Cuba|19.99667|-75.91583|0
La Risueña|Santiago de Cuba|20.05|-75.825|0
La Rufina|Santiago de Cuba|20.28333|-75.8|0
La Sabana|Santiago de Cuba|20.06442|-75.8881|0
La Sabana del Diez|Santiago de Cuba|20.37921|-75.9149|0
La Salada|Santiago de Cuba|20.31884|-76.35979|0
La Sidonia|Santiago de Cuba|20.06389|-75.49694|0
La Silviana|Santiago de Cuba|20.29102|-75.8344|0
La Socapa|Santiago de Cuba|19.97201|-75.87276|0
La Sociedad|Santiago de Cuba|20.35896|-76.20062|0
La Sociedad|Santiago de Cuba|20.08604|-75.5284|0
La Somanta|Santiago de Cuba|20.18495|-76.25504|0
La Somanta|Santiago de Cuba|20.16561|-76.21469|0
La Sucursal|Santiago de Cuba|20.1065|-76.0917|0
La Sultana|Santiago de Cuba|22.155|-75.62222|0
La Sultana|Santiago de Cuba|20.15525|-75.62351|0
La Tabla|Santiago de Cuba|20.20521|-76.39682|0
La Talí|Santiago de Cuba|20.02261|-75.58714|0
La Teresa|Santiago de Cuba|20.27167|-75.97028|0
La Torcaza|Santiago de Cuba|20.21176|-76.17268|0
La Torre|Santiago de Cuba|20.11366|-75.73054|0
La Trinchera|Santiago de Cuba|20.1393|-76.09576|0
La Trinidad|Santiago de Cuba|20.2335|-75.69778|0
La Trinidad|Santiago de Cuba|20.16291|-75.78726|0
La Unión|Santiago de Cuba|20.21059|-76.3731|0
La Unión|Santiago de Cuba|20.12537|-76.05123|0
La Uvita|Santiago de Cuba|19.95248|-76.69927|0
La Valeriana|Santiago de Cuba|20.02187|-75.53837|0
La Veguita|Santiago de Cuba|20.03972|-75.79667|0
La Victoria|Santiago de Cuba|20.34339|-76.32967|0
La Victoria|Santiago de Cuba|20.12566|-76.34402|0
La Victoria Abajo|Santiago de Cuba|20.2473|-75.6812|0
La Yagruma|Santiago de Cuba|19.97639|-75.97833|0
La Yamagua Abajo|Santiago de Cuba|20.03538|-76.23832|0
La Yuca|Santiago de Cuba|20.21846|-75.97353|0
La Zarza|Santiago de Cuba|20.00163|-76.40084|0
La Zorrita|Santiago de Cuba|19.89117|-76.97987|0
Laguna Blanca|Santiago de Cuba|20.40057|-76.14113|0
Lagunita|Santiago de Cuba|20.45648|-75.46028|0
Landíaz|Santiago de Cuba|20.4|-75.95|0
Las Auras|Santiago de Cuba|20.21667|-76.35|0
Las Bijas|Santiago de Cuba|19.96227|-76.55684|0
Las Bocas|Santiago de Cuba|20.12517|-76.33573|0
Las Calabazas|Santiago de Cuba|19.98384|-76.40596|0
Las Chivas|Santiago de Cuba|20.1507|-75.91581|0
Las Coloradas|Santiago de Cuba|20.10516|-76.15184|0
Las Coloradas|Santiago de Cuba|19.98233|-76.28745|0
Las Cruces|Santiago de Cuba|20.25|-76.21667|0
Las Cruces|Santiago de Cuba|20.24997|-76.14154|0
Las Cuatro Ruedas|Santiago de Cuba|20.2244|-76.05021|0
Las Cuevas|Santiago de Cuba|19.94001|-76.86185|0
Las Cuevitas|Santiago de Cuba|20.07529|-76.37254|0
Las Delicias|Santiago de Cuba|20.18901|-75.61901|0
Las Flores|Santiago de Cuba|20.04858|-75.77877|0
Las Guásimas|Santiago de Cuba|19.99241|-75.71808|0
Las Guásimas|Santiago de Cuba|20.32857|-76.21002|0
Las Lagunas|Santiago de Cuba|19.99135|-75.79424|0
Las Lajas|Santiago de Cuba|20.06613|-75.77721|0
Las Llanadas|Santiago de Cuba|20.26146|-76.32419|0
Las Manantiales|Santiago de Cuba|20.18333|-76.3|0
Las Manuelas|Santiago de Cuba|20.22076|-76.36567|0
Las Marías|Santiago de Cuba|20.22374|-76.19803|0
Las Mercedes|Santiago de Cuba|20.28333|-75.98333|0
Las Piedras|Santiago de Cuba|20.34822|-76.3545|0
Las Piñas|Santiago de Cuba|19.95738|-76.68307|0
Las Vegas|Santiago de Cuba|20.01879|-75.7811|0
Las Ventas de Casanovas|Santiago de Cuba|20.33333|-76.26667|0
Las Yaguas|Santiago de Cuba|20.06598|-75.5665|0
Laura|Santiago de Cuba|20.16361|-75.67278|0
Laureano Sánchez|Santiago de Cuba|20.32162|-76.16203|0
Leonor|Santiago de Cuba|20.26396|-75.58331|0
Lepuart|Santiago de Cuba|20.07483|-75.47715|0
Limonar|Santiago de Cuba|20.27022|-75.51518|0
Limoncito|Santiago de Cuba|20.1704|-76.17571|0
Limoncito Abajo|Santiago de Cuba|19.96164|-76.64937|0
Limoncito La Caridad|Santiago de Cuba|19.96054|-75.60092|0
Limones|Santiago de Cuba|19.94029|-76.98373|0
Lindelie|Santiago de Cuba|20.36667|-75.91667|0
Loma Azul|Santiago de Cuba|20.27668|-75.53189|0
Loma Blanca|Santiago de Cuba|20.31384|-75.59684|0
Loma La Redonda|Santiago de Cuba|20.02339|-75.64489|0
Loma del Gato|Santiago de Cuba|20.13983|-75.68983|0
Lora|Santiago de Cuba|20.45902|-76.03102|0
Los Anoncillos|Santiago de Cuba|20.34653|-75.99366|0
Los Bauta|Santiago de Cuba|20.41443|-75.5962|0
Los Camilitos|Santiago de Cuba|20.20178|-76.204|0
Los Caroes|Santiago de Cuba|20.43868|-75.57281|0
Los Cedros|Santiago de Cuba|20.35405|-76.09217|0
Los Chinos|Santiago de Cuba|20.25|-76.23333|0
Los Colorados|Santiago de Cuba|20.44827|-75.57954|0
Los Coquitos|Santiago de Cuba|20.22958|-76.01597|0
Los Coquitos|Santiago de Cuba|19.98874|-75.77302|0
Los Gallegas|Santiago de Cuba|20.15|-76.26667|0
Los Gallegos|Santiago de Cuba|19.97606|-76.52087|0
Los Gallegos|Santiago de Cuba|19.97835|-76.49117|0
Los Guaos|Santiago de Cuba|20.22559|-75.97966|0
Los Hernández|Santiago de Cuba|20.14154|-76.24654|0
Los Jibaros|Santiago de Cuba|19.98574|-76.34132|0
Los Lajiales|Santiago de Cuba|20.07144|-76.26299|0
Los Laureles|Santiago de Cuba|20.09958|-76.25605|0
Los Lazos|Santiago de Cuba|20.42151|-75.56868|0
Los Lirios Abajo|Santiago de Cuba|19.99266|-76.3077|0
Los Maceos|Santiago de Cuba|20.22291|-75.58222|0
Los Maizales|Santiago de Cuba|20.40985|-75.49725|0
Los Marañones|Santiago de Cuba|20.06815|-75.76168|0
Los Martínez|Santiago de Cuba|20.23525|-75.94318|0
Los Moragas|Santiago de Cuba|20.28506|-75.5339|0
Los Negros|Santiago de Cuba|20.23097|-76.31244|0
Los Negros|Santiago de Cuba|20.45264|-75.62056|0
Los Olleres|Santiago de Cuba|20.23793|-75.9503|0
Los Pasos|Santiago de Cuba|20.30184|-76.14764|0
Los Pinos|Santiago de Cuba|20.27149|-76.02857|0
Los Ramos|Santiago de Cuba|20.18617|-75.62483|0
Los Regajeros|Santiago de Cuba|20.29622|-76.36091|0
Los Reynaldo|Santiago de Cuba|20.1859|-75.49023|0
Los Tinajones|Santiago de Cuba|20.27049|-76.2631|0
Los Ventorrillos|Santiago de Cuba|20.38307|-76.14034|0
López|Santiago de Cuba|20.28333|-75.86667|0
Macagual|Santiago de Cuba|19.92116|-76.96779|0
Maceiras|Santiago de Cuba|20.12629|-75.74248|0
Maffo|Santiago de Cuba|20.28176|-76.2585|0
Magueyal|Santiago de Cuba|20.41517|-75.4831|0
Magueyal|Santiago de Cuba|20.35879|-75.77236|0
Maibío|Santiago de Cuba|20.29996|-75.98775|0
Majaguabo|Santiago de Cuba|20.25|-75.83333|0
Majagual|Santiago de Cuba|20.13039|-76.07012|0
Manacal|Santiago de Cuba|19.98088|-75.98316|0
Manacal|Santiago de Cuba|19.98278|-75.98167|0
Manacal|Santiago de Cuba|20.21953|-75.64474|0
Manacas|Santiago de Cuba|20.3|-76.23333|0
Manacas|Santiago de Cuba|20.20969|-76.25606|0
Manacas|Santiago de Cuba|20.14954|-76.13419|0
Manacas|Santiago de Cuba|20.10863|-75.76095|0
Managuaco|Santiago de Cuba|20.3605|-76.31089|0
Manantuaba|Santiago de Cuba|20.07359|-75.88573|0
Manaquita|Santiago de Cuba|20.18756|-76.28463|0
Manga|Santiago de Cuba|20.43036|-75.57993|0
Mangos de Baraguá|Santiago de Cuba|20.46237|-75.97415|0
Mangos de Baraguá|Santiago de Cuba|20.46199|-75.9733|0
Mangos de Baraguá|Santiago de Cuba|20.46528|-75.97389|0
Mangos de Polilla|Santiago de Cuba|20.34887|-75.52277|0
Manguitas|Santiago de Cuba|20.3|-75.83333|0
Manguitos|Santiago de Cuba|20.3|-75.83333|0
Maniguero|Santiago de Cuba|20.4|-75.41667|0
Manuelica|Santiago de Cuba|19.98773|-76.12543|0
Manzanillo|Santiago de Cuba|20.39503|-75.41126|0
Manón|Santiago de Cuba|20.31667|-76.01667|0
Mao|Santiago de Cuba|20.09111|-75.8025|0
Maquibora|Santiago de Cuba|20.15657|-76.18893|0
Mar Verde|Santiago de Cuba|19.9993|-76.77961|0
Mar Verde Playa|Santiago de Cuba|19.96712|-75.93901|0
Marañón Forestal|Santiago de Cuba|19.98081|-76.37613|0
Margot|Santiago de Cuba|20.43254|-75.40781|0
Marianaje|Santiago de Cuba|20.02831|-75.77562|0
Maroto|Santiago de Cuba|20.22472|-75.80611|0
Martinica|Santiago de Cuba|20.38333|-75.66667|0
María del Pilar|Santiago de Cuba|19.92902|-75.43323|0
Mata Indio|Santiago de Cuba|20.20824|-75.58919|0
Matahambre|Santiago de Cuba|20.28449|-75.50358|0
Matayegua|Santiago de Cuba|20.09476|-75.69633|0
Matelero|Santiago de Cuba|20.01655|-76.15805|0
Matilde|Santiago de Cuba|20.08333|-76.0|0
Matías|Santiago de Cuba|20.16197|-76.33011|0
Mayarí Arriba|Santiago de Cuba|20.41553|-75.53088|0
Mayito|Santiago de Cuba|20.3167|-76.03472|0
Mayo|Santiago de Cuba|20.48333|-75.96667|0
Medimarg|Santiago de Cuba|19.98167|-75.87|0
Melchor Pérez|Santiago de Cuba|20.47599|-76.00149|0
Melgarejo|Santiago de Cuba|20.06058|-75.93845|0
Melilla|Santiago de Cuba|20.25366|-75.94842|0
Mella|Santiago de Cuba|20.36627|-75.90995|0
Mella|Santiago de Cuba|20.36639|-75.90889|0
Menocal|Santiago de Cuba|20.36667|-75.98333|0
Mina El Quinto|Santiago de Cuba|20.11064|-75.7216|0
Mina Tordera|Santiago de Cuba|20.10576|-75.74637|0
Minas de Cambute|Santiago de Cuba|20.13522|-76.18339|0
Minas de Manganeso|Santiago de Cuba|20.2903|-75.91406|0
Minas de San Miguel|Santiago de Cuba|20.02104|-76.54179|0
Mirador|Santiago de Cuba|20.09861|-75.805|0
Mogote el Gato|Santiago de Cuba|20.20051|-76.29131|0
Monjarás|Santiago de Cuba|20.10846|-76.33245|0
Monserrate|Santiago de Cuba|20.06649|-75.69244|0
Monte Dos Leguas|Santiago de Cuba|20.27199|-75.90457|0
Montompelo|Santiago de Cuba|20.05785|-76.3265|0
Morón de Palencia|Santiago de Cuba|20.13641|-75.76144|0
Moya|Santiago de Cuba|19.97166|-75.69967|0
Municiones|Santiago de Cuba|20.49077|-75.94437|0
Mártires de Barbados|Santiago de Cuba|20.3359|-76.32971|0
Naranjal|Santiago de Cuba|20.41667|-75.91667|0
Navelo|Santiago de Cuba|20.10833|-75.50167|0
Negritos|Santiago de Cuba|20.21667|-76.33333|0
Nelson|Santiago de Cuba|20.33333|-75.88333|0
Niguabo|Santiago de Cuba|20.3029|-76.01963|0
Niguabo Tres|Santiago de Cuba|20.29587|-76.02451|0
Nima Nima|Santiago de Cuba|19.99485|-75.97352|0
Nolasco|Santiago de Cuba|20.30317|-76.19012|0
Nueva Isabel|Santiago de Cuba|20.08254|-75.59658|0
Nueva Sofía|Santiago de Cuba|20.04444|-75.59194|0
Nuevo Modelo|Santiago de Cuba|19.95|-75.61667|0
Nuevo Mundo|Santiago de Cuba|20.29072|-75.70781|0
Nuevo Santiago|Santiago de Cuba|19.98071|-75.85054|0
Nuevo Songo|Santiago de Cuba|20.16887|-75.69822|0
Ocho de Marzo|Santiago de Cuba|20.00947|-75.7576|0
Ocujal del Turquino|Santiago de Cuba|19.93685|-76.80398|0
Ojo de Agua|Santiago de Cuba|20.18333|-76.25|0
Ojo de Agua|Santiago de Cuba|20.31249|-75.56279|0
Ojo de Agua|Santiago de Cuba|20.13408|-75.49946|0
Olimpo|Santiago de Cuba|20.17567|-75.53449|0
Orejón|Santiago de Cuba|20.23664|-75.93109|0
Oriente|Santiago de Cuba|20.30616|-76.08032|0
Oriente, Antigua Provincia|Santiago de Cuba|20.47509|-75.88397|0
Oros|Santiago de Cuba|20.28333|-75.93333|0
Palenque|Santiago de Cuba|20.14524|-75.55421|0
Palma Mocha|Santiago de Cuba|19.93449|-76.88178|0
Palma Soriano|Santiago de Cuba|20.21149|-75.99438|102826
Palmarejo|Santiago de Cuba|20.18077|-75.5487|0
Palmarejo|Santiago de Cuba|19.93255|-75.49823|0
Palmarito|Santiago de Cuba|20.01854|-76.23784|0
Palmarito|Santiago de Cuba|20.05756|-75.5144|0
Palmarito Ocho|Santiago de Cuba|20.32763|-75.94512|0
Palmarito de Cauto|Santiago de Cuba|20.32009|-75.91706|0
Palmira|Santiago de Cuba|20.11693|-75.7941|0
Palmira|Santiago de Cuba|20.26667|-75.7|0
Palo Picado|Santiago de Cuba|20.2858|-76.13965|0
Palo Picao de Xavier|Santiago de Cuba|20.3089|-76.10837|0
Pan de Azúcar|Santiago de Cuba|20.35328|-75.4556|0
Paniagua|Santiago de Cuba|20.51866|-75.98605|0
Paquito Rosales|Santiago de Cuba|20.19919|-75.78207|0
Paraná|Santiago de Cuba|20.56047|-76.04452|0
Paraíso|Santiago de Cuba|20.055|-75.99639|0
Parcelación Aguero|Santiago de Cuba|20.03333|-75.85|0
Paso Estancia|Santiago de Cuba|20.39767|-75.9654|0
Paso Hondo|Santiago de Cuba|20.20361|-75.73267|0
Paso La Mina|Santiago de Cuba|20.11888|-76.25352|0
Paso Seco|Santiago de Cuba|20.26398|-76.28476|0
Paso de Lajas|Santiago de Cuba|20.15817|-75.46914|0
Patrocinio|Santiago de Cuba|20.11773|-75.55813|0
Pedernal|Santiago de Cuba|20.39535|-75.78899|0
Pedregoso Abajo|Santiago de Cuba|20.1658|-76.25039|0
Peladero|Santiago de Cuba|20.3877|-75.61274|0
Peladero|Santiago de Cuba|19.96581|-76.67895|0
Perico|Santiago de Cuba|20.06444|-75.46972|0
Perseverancia|Santiago de Cuba|20.14611|-75.79861|0
Perseverancia|Santiago de Cuba|20.10784|-75.56421|0
Pimienta Dos|Santiago de Cuba|19.98641|-75.49892|0
Pinalito|Santiago de Cuba|20.3752|-75.87197|0
Pinalito|Santiago de Cuba|20.04422|-75.87607|0
Pinar Redondo|Santiago de Cuba|20.39808|-75.82311|0
Pinar de las Canas|Santiago de Cuba|20.03185|-76.32219|0
Platanal|Santiago de Cuba|20.38817|-75.74006|0
Platanillo|Santiago de Cuba|20.15143|-75.71364|0
Playa Blanca|Santiago de Cuba|19.96106|-76.35335|0
Playa Bueycabón|Santiago de Cuba|19.96028|-75.95417|0
Playa de Aguadores|Santiago de Cuba|19.96768|-75.83267|0
Ponupo|Santiago de Cuba|20.14479|-75.6299|0
Potrerillo|Santiago de Cuba|19.93807|-76.82085|0
Poza Blanca|Santiago de Cuba|20.17593|-75.85653|0
Poza Negra|Santiago de Cuba|19.95856|-75.51371|0
Pozo Blanco|Santiago de Cuba|20.3654|-76.25198|0
Pozo Prieto|Santiago de Cuba|20.16667|-76.36667|0
Prosperidad|Santiago de Cuba|20.08694|-75.78861|0
Providencia|Santiago de Cuba|20.08904|-75.65368|0
Provisional Cuatro|Santiago de Cuba|20.41354|-76.1317|0
Provisional Doce|Santiago de Cuba|20.42563|-76.15111|0
Pueblo Nuevo|Santiago de Cuba|20.3115|-76.31302|0
Pueblo Nuevo|Santiago de Cuba|20.06837|-76.02232|0
Pueblo Nuevo|Santiago de Cuba|20.20103|-75.64929|0
Pueblo Nuevo La Cuchilla|Santiago de Cuba|20.20748|-76.02343|0
Puerto Boniato|Santiago de Cuba|20.09883|-75.80425|0
Puerto Pelado|Santiago de Cuba|20.07015|-75.83325|0
Puerto Rico|Santiago de Cuba|20.14534|-76.28111|0
Puerto Siboney|Santiago de Cuba|19.96423|-75.7134|0
Puerto de Moya|Santiago de Cuba|20.062|-75.9852|0
Punta Gorda|Santiago de Cuba|19.98478|-75.87285|0
Punto Nuevo|Santiago de Cuba|19.98011|-76.43735|0
Purial|Santiago de Cuba|20.21667|-76.35|0
Purial Arriba|Santiago de Cuba|20.13673|-76.39894|0
Purialón|Santiago de Cuba|19.94427|-76.93225|0
Puyáns|Santiago de Cuba|20.41667|-75.98333|0
Quemadito|Santiago de Cuba|20.33333|-76.0|0
Quemadito|Santiago de Cuba|20.32694|-75.99083|0
Quemadito|Santiago de Cuba|20.37137|-75.94602|0
Quiebra Seca|Santiago de Cuba|19.98063|-76.31473|0
Quintero|Santiago de Cuba|20.04167|-75.81667|0
Quiviján|Santiago de Cuba|19.99269|-76.1989|0
Rafael Reyes|Santiago de Cuba|20.19653|-75.83435|0
Ramón Conde|Santiago de Cuba|20.08028|-75.41583|0
Ramón de Guaninao|Santiago de Cuba|20.18032|-76.13202|0
Ramón de las Yaguas|Santiago de Cuba|20.03333|-75.46667|0
Rancho Club|Santiago de Cuba|19.96625|-75.95307|0
Recompensa|Santiago de Cuba|20.17785|-75.72503|0
Regina|Santiago de Cuba|20.49345|-76.04886|0
Remanganagua|Santiago de Cuba|20.31246|-76.16017|0
Reparto Altamira|Santiago de Cuba|20.01667|-75.83333|0
Reparto Belmare|Santiago de Cuba|20.0|-75.85|0
Reparto Dagnesse|Santiago de Cuba|20.01667|-75.83333|0
Reparto Desi|Santiago de Cuba|20.01667|-75.81667|0
Reparto Fomento|Santiago de Cuba|20.03333|-75.81667|0
Reparto La Asunción|Santiago de Cuba|20.01667|-75.81667|0
Reparto Los Olmos|Santiago de Cuba|20.03333|-75.81667|0
Reparto Merrimac|Santiago de Cuba|19.98333|-75.85|0
Reparto Municipal|Santiago de Cuba|20.01667|-75.81667|0
Reparto Punta Gorda|Santiago de Cuba|19.98333|-75.85|0
Reparto Santa Bárbara|Santiago de Cuba|20.01667|-75.8|0
Reparto Veguita de Galo|Santiago de Cuba|20.01667|-75.81667|0
Reparto Villa Lon|Santiago de Cuba|20.01667|-75.81667|0
Reparto Vista Alegre|Santiago de Cuba|20.01667|-75.8|0
Reparto de la torre|Santiago de Cuba|20.01278|-75.83461|0
Resbaloso|Santiago de Cuba|20.38742|-76.23868|0
Resolución|Santiago de Cuba|20.08304|-76.09451|0
Retiro|Santiago de Cuba|20.09722|-75.51889|0
Rihíto Chupadores|Santiago de Cuba|20.24243|-76.38402|0
Rihíto Matías|Santiago de Cuba|20.18077|-76.35024|0
Rincón de Ceiba|Santiago de Cuba|20.21284|-76.14014|0
Rio Jagua|Santiago de Cuba|20.36667|-75.98333|0
Robert|Santiago de Cuba|20.16667|-76.21667|0
Rodrigo Campo|Santiago de Cuba|20.25056|-76.13225|0
Romana Siete|Santiago de Cuba|20.2647|-76.1646|0
Rosario|Santiago de Cuba|20.38601|-75.47422|0
Rosita|Santiago de Cuba|20.1|-75.58333|0
Río Arriba|Santiago de Cuba|20.25138|-75.47891|0
Río Grande|Santiago de Cuba|20.44393|-75.39777|0
Río Grande|Santiago de Cuba|20.17021|-75.88759|0
Río Grande|Santiago de Cuba|19.95706|-76.49512|0
Río Seco|Santiago de Cuba|20.00013|-76.25236|0
Sabana|Santiago de Cuba|20.32927|-75.9723|0
Sabana Abajo|Santiago de Cuba|20.18252|-75.50642|0
Sabana Abajo|Santiago de Cuba|20.18303|-75.50621|0
Sabanilla|Santiago de Cuba|20.41194|-75.58885|0
Sabanilla|Santiago de Cuba|20.18224|-75.57771|0
Sabanilla|Santiago de Cuba|20.31244|-75.69508|0
Sabanita|Santiago de Cuba|20.23333|-76.16667|0
Sabicú|Santiago de Cuba|20.18644|-75.99093|0
Saito|Santiago de Cuba|20.28333|-75.46667|0
Salado|Santiago de Cuba|20.41667|-76.23333|0
Salamanca|Santiago de Cuba|19.98333|-75.68333|0
Salvadera|Santiago de Cuba|20.31865|-76.01104|0
Salvador Rosales|Santiago de Cuba|20.14518|-75.73769|0
San Agustín|Santiago de Cuba|19.98252|-75.93986|0
San Alejandro|Santiago de Cuba|20.13198|-75.50623|0
San Alfonso|Santiago de Cuba|20.34848|-75.6996|0
San Andrés|Santiago de Cuba|20.23056|-75.71583|0
San Benito|Santiago de Cuba|20.35|-75.51667|0
San Benito de Mayarí|Santiago de Cuba|20.37796|-75.556|0
San Benito del Crucero|Santiago de Cuba|20.19999|-75.67937|0
San Carlos|Santiago de Cuba|20.13333|-76.13333|0
San Enrique|Santiago de Cuba|19.99465|-75.70958|0
San Felipe|Santiago de Cuba|20.1924|-75.86728|0
San Fermín|Santiago de Cuba|20.12849|-76.23849|0
San Fermín|Santiago de Cuba|20.01425|-76.23034|0
San Fernando|Santiago de Cuba|20.20056|-75.96778|0
San Fernando|Santiago de Cuba|20.10525|-75.7929|0
San Fernando de Barajagua|Santiago de Cuba|20.09944|-75.72444|0
San Francisco|Santiago de Cuba|20.24487|-76.02655|0
San Jerónimo|Santiago de Cuba|20.15194|-75.73333|0
San Jerónimo de Jarahueca|Santiago de Cuba|20.35|-75.58333|0
San Jorge|Santiago de Cuba|20.13247|-76.14449|0
San José|Santiago de Cuba|20.24147|-75.86172|0
San José|Santiago de Cuba|20.05083|-75.99111|0
San José|Santiago de Cuba|20.03917|-75.77528|0
San José|Santiago de Cuba|20.23333|-76.06667|0
San José|Santiago de Cuba|20.01121|-75.74651|0
San José|Santiago de Cuba|19.99498|-75.51022|0
San José|Santiago de Cuba|20.04155|-76.23422|0
San Juan|Santiago de Cuba|20.05|-75.68333|0
San Juan|Santiago de Cuba|19.99778|-75.87778|0
San Juan de Buenavista|Santiago de Cuba|20.11166|-75.83121|0
San Leandro|Santiago de Cuba|20.15861|-75.92194|0
San Lorenzo|Santiago de Cuba|20.16667|-76.28333|0
San Lorenzo|Santiago de Cuba|20.07068|-76.28936|0
San Luis|Santiago de Cuba|20.18813|-75.8503|67293
San Luis|Santiago de Cuba|19.99398|-76.0586|0
San Luis|Santiago de Cuba|20.09972|-75.74722|0
San Luis de Jagua|Santiago de Cuba|20.15298|-75.72788|0
San Manuel de Villanueva|Santiago de Cuba|20.15|-76.1|0
San Marcos|Santiago de Cuba|20.15|-75.71667|0
San Miguel|Santiago de Cuba|20.09806|-75.84028|0
San Miguel|Santiago de Cuba|20.06417|-75.79056|0
San Miguel de Parada|Santiago de Cuba|20.03694|-75.88944|0
San Nicolás|Santiago de Cuba|20.3|-75.91667|0
San Nicolás|Santiago de Cuba|20.28333|-75.9|0
San Nicolás|Santiago de Cuba|20.43902|-75.41503|0
San Pedro|Santiago de Cuba|20.24889|-75.75806|0
San Pedro|Santiago de Cuba|20.1725|-75.78|0
San Pedro|Santiago de Cuba|20.13333|-76.13333|0
San Pedro|Santiago de Cuba|20.04972|-75.82556|0
San Pedro|Santiago de Cuba|20.4|-76.13333|0
San Piñí|Santiago de Cuba|20.17301|-76.23124|0
San Pol|Santiago de Cuba|19.95704|-75.60669|0
San Salvador|Santiago de Cuba|20.14518|-75.73769|0
San Vicente|Santiago de Cuba|20.09115|-75.77638|0
Santa Ana|Santiago de Cuba|20.10048|-75.54533|0
Santa Clara|Santiago de Cuba|20.08944|-75.78417|0
Santa Clara|Santiago de Cuba|20.06531|-76.04798|0
Santa Elena|Santiago de Cuba|20.03611|-75.85417|0
Santa Elena|Santiago de Cuba|20.43132|-76.16565|0
Santa Fe|Santiago de Cuba|20.36667|-75.88333|0
Santa Filomena|Santiago de Cuba|20.11488|-75.91329|0
Santa Isabel|Santiago de Cuba|20.15|-75.51667|0
Santa Isabel|Santiago de Cuba|20.08333|-75.48333|0
Santa Isabel|Santiago de Cuba|20.28342|-75.86216|0
Santa Isabel|Santiago de Cuba|19.95502|-75.67182|0
Santa Marina|Santiago de Cuba|20.25821|-75.83984|0
Santa María|Santiago de Cuba|20.06056|-75.80806|0
Santa María|Santiago de Cuba|20.28005|-75.92216|0
Santa María|Santiago de Cuba|19.96592|-75.61998|0
Santa María del Loreto|Santiago de Cuba|20.07658|-75.55521|0
Santa Rita|Santiago de Cuba|20.17611|-75.97333|0
Santa Rita|Santiago de Cuba|20.00598|-76.09561|0
Santa Rita|Santiago de Cuba|20.21403|-75.90704|0
Santa Rita|Santiago de Cuba|20.176|-76.03579|0
Santa Rita de Burene|Santiago de Cuba|20.21121|-75.9166|0
Santa Rita de Orejón|Santiago de Cuba|20.2184|-75.93115|0
Santa Rita de Tempú|Santiago de Cuba|20.16449|-76.04919|0
Santa Rosa|Santiago de Cuba|20.25386|-75.8037|0
Santa Rosa|Santiago de Cuba|20.19421|-76.07157|0
Santa Rosa|Santiago de Cuba|20.00347|-75.8043|0
Santa Rosa de Sevilla|Santiago de Cuba|19.97408|-76.34448|0
Santa Teresa|Santiago de Cuba|20.04417|-75.77917|0
Santiago de Cuba|Santiago de Cuba|20.02287|-75.82171|555865
Santo Tomás|Santiago de Cuba|20.04579|-75.767|0
Sao Naranjo|Santiago de Cuba|20.46821|-75.60154|0
Sao Quemado|Santiago de Cuba|20.31723|-75.84452|0
Sara Veinte|Santiago de Cuba|20.34501|-76.05767|0
Sariol|Santiago de Cuba|20.24903|-76.00571|0
Seboruco|Santiago de Cuba|20.32966|-75.58027|0
Segrego Almeida|Santiago de Cuba|20.5|-75.98333|0
Segrego de Palmarejo|Santiago de Cuba|20.16252|-75.55667|0
Segundo Frente|Santiago de Cuba|20.41384|-75.49635|0
Severino|Santiago de Cuba|20.38535|-76.09063|0
Sevilla|Santiago de Cuba|20.00752|-75.73244|0
Siboney|Santiago de Cuba|19.96097|-75.70876|0
Siete Vista|Santiago de Cuba|19.98641|-75.92278|0
Sigua|Santiago de Cuba|19.90059|-75.50348|0
Simpatía|Santiago de Cuba|20.07667|-75.62417|0
Sitio Campo|Santiago de Cuba|20.23985|-75.53691|0
Socorro|Santiago de Cuba|20.17222|-75.67611|0
Soledad|Santiago de Cuba|20.41876|-75.46335|0
Soledad|Santiago de Cuba|20.01683|-75.72121|0
Solís|Santiago de Cuba|20.11667|-76.1|0
Sonador|Santiago de Cuba|19.9944|-76.43864|0
Suma Paz|Santiago de Cuba|20.10944|-75.66889|0
Sumidero|Santiago de Cuba|20.34648|-75.66293|0
Surgidero de Sigua|Santiago de Cuba|19.8878|-75.52227|0
Tabacal|Santiago de Cuba|19.96669|-76.36157|0
Tejar|Santiago de Cuba|19.98694|-75.80278|0
Tercer Frente|Santiago de Cuba|20.16102|-76.30933|0
Thompson|Santiago de Cuba|20.41082|-75.99613|0
Ti Abajo|Santiago de Cuba|20.16677|-75.61207|0
Ti Arriba|Santiago de Cuba|20.11751|-75.60448|0
Tinaja|Santiago de Cuba|20.35366|-76.00992|0
Toro Abajo|Santiago de Cuba|20.36522|-75.55434|0
Treinta de Noviembre|Santiago de Cuba|20.13805|-75.72959|0
Tres Brazos|Santiago de Cuba|20.06417|-75.46139|0
Tres Cruces|Santiago de Cuba|20.23333|-76.18333|0
Tres Hermanos|Santiago de Cuba|20.12|-75.54611|0
Tres Potencias|Santiago de Cuba|20.36125|-75.72273|0
Tres de Cabaña|Santiago de Cuba|20.11858|-75.45378|0
Trocones|Santiago de Cuba|20.28749|-75.92346|0
Tumba Siete|Santiago de Cuba|20.43787|-75.5059|0
Tumba Siete Cooperativo|Santiago de Cuba|20.42573|-75.51397|0
Tunalito|Santiago de Cuba|19.92319|-75.44328|0
Tío Felipe|Santiago de Cuba|20.38068|-75.42588|0
Ullao|Santiago de Cuba|20.17141|-75.80161|0
Uvero|Santiago de Cuba|19.95342|-76.59376|0
Valle Frío|Santiago de Cuba|20.12718|-76.32319|0
Varona|Santiago de Cuba|20.5|-75.95|0
Vega Botada|Santiago de Cuba|20.16472|-75.82139|0
Vega Grande|Santiago de Cuba|20.19944|-75.99639|0
Vega Honda|Santiago de Cuba|20.24376|-75.99265|0
Vega Larga|Santiago de Cuba|20.28333|-76.15|0
Vega Larga|Santiago de Cuba|20.06667|-76.36667|0
Vega de Limones|Santiago de Cuba|20.15507|-76.3178|0
Veinte Caballerías|Santiago de Cuba|19.95006|-75.5484|0
Veintiocho de Septiembre|Santiago de Cuba|20.18703|-75.9706|0
Veintiséis de Julio|Santiago de Cuba|20.27833|-76.2773|0
Vereda Las Lajas|Santiago de Cuba|20.08328|-75.79075|0
Versalles|Santiago de Cuba|19.99631|-75.83824|0
Victoria|Santiago de Cuba|20.15|-76.15|0
Vila|Santiago de Cuba|20.35|-76.13333|0
Vinent|Santiago de Cuba|19.95363|-75.62524|0
Visitación|Santiago de Cuba|20.06667|-75.61667|0
Vista Alegre|Santiago de Cuba|20.02778|-75.79583|0
Vista Alegre|Santiago de Cuba|20.30007|-76.32552|0
Viuda Victoria|Santiago de Cuba|19.98694|-75.98222|0
Way de Bío Paso|Santiago de Cuba|20.51111|-76.04707|0
Xavier|Santiago de Cuba|20.31109|-76.11595|0
Yaguasí Arriba|Santiago de Cuba|20.45866|-75.58577|0
Yamagua de Puyáns|Santiago de Cuba|20.4|-75.55|0
Yarayabo|Santiago de Cuba|20.15649|-75.94528|0
Yaveremos|Santiago de Cuba|20.3757|-76.08984|0
Yerba de Guinea|Santiago de Cuba|20.0918|-75.52656|0
Zacatecas|Santiago de Cuba|20.06082|-75.73684|0
Abel Santamaría|Villa Clara|22.59348|-79.85456|0
Adela|Villa Clara|22.38333|-79.5|0
Adelaida|Villa Clara|22.68333|-79.93333|0
Adelaida|Villa Clara|22.51667|-79.55|0
Aguacate|Villa Clara|22.81667|-80.23333|0
Aguacate|Villa Clara|22.64|-80.105|0
Aguacate|Villa Clara|22.86667|-80.325|0
Aguada|Villa Clara|22.7025|-79.69417|0
Aguada La Piedra|Villa Clara|22.64334|-79.97857|0
Aguada de Carillo|Villa Clara|22.33333|-79.43333|0
Aguada de Moya|Villa Clara|22.54692|-79.7201|2967
Aguadita|Villa Clara|22.4|-80.2|0
Aguadita|Villa Clara|22.59338|-80.19328|0
Aguano|Villa Clara|22.4735|-79.64638|0
Aguas Azules|Villa Clara|22.41667|-79.6|0
Aguas Blancas|Villa Clara|22.27123|-79.98302|0
Aguas Claras|Villa Clara|21.99708|-79.99786|0
Aguijón|Villa Clara|22.48333|-79.78333|0
Ahocinado|Villa Clara|22.43333|-79.95|0
Alameda|Villa Clara|22.26726|-79.42409|0
Alcantarilla|Villa Clara|22.25|-79.78333|0
Aldaz|Villa Clara|22.81667|-79.96667|0
Alegría|Villa Clara|22.63038|-79.88378|0
Alejandrina|Villa Clara|22.81583|-79.94055|0
Alto Songo|Villa Clara|22.52694|-79.91306|0
Alto Ubero|Villa Clara|22.81667|-79.93333|0
Amaro|Villa Clara|22.67782|-80.1433|0
Amparo|Villa Clara|22.76134|-80.22887|0
América|Villa Clara|22.9|-80.35|0
América|Villa Clara|22.18333|-79.65|0
Ancora|Villa Clara|22.41667|-79.98333|0
Andrés Cuevas|Villa Clara|22.40895|-79.72319|0
Angelita|Villa Clara|22.48333|-79.61667|0
Angelita|Villa Clara|22.35227|-80.23122|0
Antonia Rosa|Villa Clara|22.58333|-79.68333|0
Antonio Blanco|Villa Clara|22.35|-79.41667|0
Antoñica|Villa Clara|22.5|-80.0|0
Antón Díaz|Villa Clara|22.4142|-80.03892|0
Aparicio|Villa Clara|22.48333|-80.18333|0
Arango|Villa Clara|22.49369|-80.06297|0
Araujo|Villa Clara|22.62023|-79.89917|0
Armonía|Villa Clara|22.80517|-79.96391|0
Arroyo Bermejo|Villa Clara|22.04301|-79.92886|0
Arroyo Blanco|Villa Clara|22.2238|-79.89759|0
Arroyo Frío|Villa Clara|21.84878|-79.64445|0
Arroyo La Barreta|Villa Clara|22.2|-79.86667|0
Arroyo Naranjo|Villa Clara|22.68077|-79.70403|0
Arroyo Seco|Villa Clara|22.13115|-79.78397|0
Arroyo del Medio|Villa Clara|22.23801|-79.74627|0
Arroyón|Villa Clara|22.30103|-79.5664|0
Arsenio Moreno|Villa Clara|22.7|-79.86667|0
Artiles|Villa Clara|22.56667|-80.16667|0
Arístides|Villa Clara|22.8|-80.28333|0
Aserradero|Villa Clara|22.01778|-79.98972|0
Asunción|Villa Clara|22.5|-80.15|0
Avelina|Villa Clara|22.38333|-79.61667|0
Avilés|Villa Clara|22.56667|-79.73333|0
Ayagán|Villa Clara|22.55833|-79.92087|0
Bagazal|Villa Clara|22.51071|-79.90635|0
Baldo|Villa Clara|22.75|-79.88333|0
Banachea|Villa Clara|22.40723|-79.58155|0
Barrenechea|Villa Clara|22.6|-79.86667|0
Barrio Blume Caliente|Villa Clara|22.55275|-79.81818|0
Barrio La Loma|Villa Clara|22.5465|-79.8153|0
Bartolico|Villa Clara|22.41799|-79.55751|0
Bartolomé|Villa Clara|22.44231|-79.55138|0
Batalla|Villa Clara|22.58333|-80.15|0
Batey Colorado|Villa Clara|22.29763|-79.38603|0
Beba|Villa Clara|22.43769|-79.72767|0
Bejuco|Villa Clara|22.4|-79.75|0
Bella Luisa|Villa Clara|22.80576|-80.1567|0
Bella Vista|Villa Clara|22.68972|-80.02667|0
Bendamio|Villa Clara|22.7835|-79.97502|0
Bendición|Villa Clara|22.68333|-80.28333|0
Benito Juárez|Villa Clara|22.28788|-79.63093|0
Bermejal|Villa Clara|22.64104|-80.27474|0
Bermejal|Villa Clara|22.64145|-80.27505|0
Biajaca|Villa Clara|22.23025|-80.07543|0
Biajacas Gordas|Villa Clara|22.38333|-79.78333|0
Blanquita|Villa Clara|22.55|-79.66667|0
Blanquita|Villa Clara|22.70281|-79.86467|0
Blanquizal|Villa Clara|22.46225|-79.76319|0
Blanquizal|Villa Clara|22.35388|-80.20365|0
Blanquizal|Villa Clara|22.46667|-79.75|0
Blanquizal|Villa Clara|22.71639|-80.00651|0
Blanquizar|Villa Clara|22.53333|-79.96667|0
Boca las Minas|Villa Clara|22.5|-79.91667|0
Bongue|Villa Clara|22.42575|-80.1654|0
Bonilla|Villa Clara|22.8375|-80.44722|0
Bonilla|Villa Clara|22.60254|-80.16546|0
Boquerones|Villa Clara|22.3664|-79.94662|0
Boquerones|Villa Clara|22.0509|-80.01144|0
Bordón|Villa Clara|22.66917|-80.30028|0
Braulio Coroneaux|Villa Clara|22.59741|-79.9445|0
Buena Vista|Villa Clara|22.73333|-79.76667|0
Buena Vista|Villa Clara|22.61667|-79.78333|0
Buena Vista|Villa Clara|22.35968|-79.48247|0
Buenaventura|Villa Clara|22.38272|-79.58454|0
Buenavista|Villa Clara|22.45|-80.01667|0
Buenavista|Villa Clara|22.17518|-79.94608|0
Báez|Villa Clara|22.21674|-79.7548|0
Báez|Villa Clara|22.9621|-80.58844|0
Búfalo|Villa Clara|22.78333|-80.65|0
CPA "Benito Ramírez"|Villa Clara|22.53985|-79.79805|147
Cabarroca|Villa Clara|22.67836|-79.71613|0
Cabrera|Villa Clara|22.81667|-80.31667|0
Cacique|Villa Clara|22.56667|-79.71667|0
Cacique|Villa Clara|22.18169|-79.62746|0
Cafetal Uno|Villa Clara|22.55685|-80.09423|0
Caguaguas de Quemado|Villa Clara|22.83565|-80.20583|0
Caguaguas de Sagua|Villa Clara|22.83488|-80.19928|0
Caibarién|Villa Clara|22.51992|-79.46601|39140
Caicaje|Villa Clara|22.33742|-79.76015|0
Caiguaje|Villa Clara|22.55|-79.56667|0
Calabazar de Sagua|Villa Clara|22.64608|-79.89633|10455
Calabazas|Villa Clara|22.18088|-79.56395|0
Calonge|Villa Clara|22.65|-80.06667|0
Calonge Gutiérrez|Villa Clara|22.88333|-80.6|0
Calzada Maceo|Villa Clara|22.61026|-79.85124|0
Camacho|Villa Clara|22.86667|-80.4|0
Camacho|Villa Clara|22.41667|-79.95|0
Camacho|Villa Clara|22.64636|-79.64532|0
Camajuaní|Villa Clara|22.48333|-79.75|35515
Camajuaní|Villa Clara|22.46539|-79.7232|0
Camarón|Villa Clara|22.4|-79.75|0
Cambaito|Villa Clara|22.50136|-79.4576|0
Camilo Cienfuegos|Villa Clara|22.43652|-79.88679|0
Camino Marrero|Villa Clara|22.48972|-79.99413|0
Can Can|Villa Clara|21.97213|-79.99125|0
Candas|Villa Clara|22.43333|-79.96667|0
Canel|Villa Clara|22.36504|-79.78987|0
Caney|Villa Clara|22.00325|-79.94767|0
Cangrejo Viejo|Villa Clara|22.25656|-79.39563|0
Canoa|Villa Clara|22.55823|-79.8319|0
Cantarrana|Villa Clara|22.2|-79.91667|0
Cantera|Villa Clara|22.48044|-79.58703|0
Capestany|Villa Clara|22.26304|-79.62697|0
Carahatas|Villa Clara|22.91527|-80.29778|0
Carahatas Viejas|Villa Clara|22.88333|-80.3|0
Cardoso|Villa Clara|22.25837|-79.99596|0
Caridad|Villa Clara|22.8|-80.16667|0
Caridad|Villa Clara|22.55|-79.65|0
Caridad|Villa Clara|22.5|-79.7|0
Carlos Baliño|Villa Clara|22.67248|-80.20242|0
Carlos Caraballo|Villa Clara|22.37994|-80.23014|0
Carmita|Villa Clara|22.46023|-80.20355|0
Carolina|Villa Clara|22.497|-79.58665|0
Carolina Segunda|Villa Clara|22.76289|-80.02757|0
Carolina las Guásimas|Villa Clara|22.5428|-80.11641|0
Carratalá|Villa Clara|22.7177|-79.72739|0
Carretera del Acueducto|Villa Clara|22.376|-79.94926|0
Carreño|Villa Clara|22.45|-79.65|0
Casa de Piedra|Villa Clara|22.2795|-79.98086|0
Casa de Tabla|Villa Clara|22.7612|-80.4114|0
Casanova-Los Patos|Villa Clara|22.26746|-79.98736|0
Casañas|Villa Clara|22.56232|-80.19403|0
Cascaja|Villa Clara|22.31667|-79.68333|0
Cascajal|Villa Clara|22.60667|-80.07278|0
Cascajal|Villa Clara|22.66873|-80.52867|0
Castaño|Villa Clara|22.408|-80.13677|0
Castaño|Villa Clara|22.55793|-79.87207|0
Castellanos|Villa Clara|22.67611|-80.07944|0
Caturla|Villa Clara|22.37275|-79.62051|0
Cayama|Villa Clara|22.80856|-80.46393|0
Cayo Alto|Villa Clara|22.65194|-80.52306|0
Cayo Bejuco|Villa Clara|22.65199|-80.52282|0
Cayo Ensenachos|Villa Clara|22.64344|-79.0886|0
Cayo Esterlin|Villa Clara|22.36|-79.97572|0
Cayo Hueso|Villa Clara|22.60387|-79.85315|0
Cayo Las Vacas|Villa Clara|22.5647|-79.57553|0
Cañada Vieja|Villa Clara|22.33503|-79.68868|0
Cañada de Agua|Villa Clara|22.43333|-79.66667|0
Cañas|Villa Clara|22.9|-80.36667|0
Cecilio Miranda|Villa Clara|22.13301|-79.97854|0
Ceiba del Conde|Villa Clara|22.85|-80.36667|0
Ceja de Tablones|Villa Clara|22.65|-80.3|0
Ceja-La Legua|Villa Clara|22.20904|-79.69134|0
Cesareo Ruiz|Villa Clara|22.81667|-80.28333|0
Chacha|Villa Clara|22.73333|-79.75|0
Charco Hondo|Villa Clara|22.56667|-79.78333|0
Charco Hondo|Villa Clara|22.53699|-79.6441|0
Chicharón|Villa Clara|22.56667|-79.81667|0
Chinchila|Villa Clara|22.81076|-80.14874|0
Chiqui Gómez|Villa Clara|22.60795|-79.72208|0
Chiquitico Fabregat|Villa Clara|22.37937|-79.54379|0
Chorrerón|Villa Clara|22.53639|-79.7131|614
Chubasco|Villa Clara|22.7|-79.86667|0
Chuchita|Villa Clara|22.82072|-80.30492|0
Chucho Alfredo|Villa Clara|22.27928|-79.40487|0
Chucho Manila|Villa Clara|22.78333|-79.95|0
Chucho Pablo|Villa Clara|22.7|-79.8|0
Chucho Potrero|Villa Clara|22.39847|-79.59459|0
Chucho Pozo|Villa Clara|22.44959|-80.18019|0
Chucho Quintero|Villa Clara|22.48333|-79.61667|0
Cien Rosas|Villa Clara|22.40602|-79.66599|0
Cifuentes|Villa Clara|22.6493|-80.04935|40142
Ciro Redondo|Villa Clara|22.15528|-80.0693|0
Ciudad Pesquera Caibarién|Villa Clara|22.51916|-79.4526|0
Clavellinas|Villa Clara|22.61667|-79.91667|0
Clavellinas|Villa Clara|22.59972|-79.9275|0
Coco Solo|Villa Clara|22.66686|-79.72613|0
Colmenar|Villa Clara|22.40981|-79.68964|0
Colonia Maceo|Villa Clara|22.63333|-79.78333|0
Colonia Martínez|Villa Clara|22.73333|-79.81667|0
Combate|Villa Clara|22.76846|-80.27299|0
Concepción|Villa Clara|22.48333|-79.7|0
Conchita|Villa Clara|22.95|-80.51667|0
Congojas|Villa Clara|22.57769|-79.88292|0
Convento|Villa Clara|22.31667|-79.4|0
Conyedo|Villa Clara|22.47809|-80.06703|0
Copa|Villa Clara|22.63179|-80.41001|0
Cordobanal|Villa Clara|22.06214|-79.96712|0
Corea|Villa Clara|22.46334|-79.65344|0
Corojo|Villa Clara|22.23333|-79.56667|0
Corona|Villa Clara|22.48333|-79.8|0
Corrales|Villa Clara|22.83333|-80.25|0
Corralillo|Villa Clara|22.98213|-80.58532|51881
Crescencio Valdés|Villa Clara|22.67329|-79.69105|0
Crimea|Villa Clara|22.90343|-80.36619|0
Crucecita|Villa Clara|22.89387|-80.63867|0
Crucero Aurora|Villa Clara|22.13882|-79.77152|0
Crucero Carmita|Villa Clara|22.45469|-79.79186|704
Crucero Carolina|Villa Clara|22.75516|-80.0524|0
Crucero Margot|Villa Clara|22.47633|-79.86741|0
Crucero Rojas|Villa Clara|22.48837|-80.13856|0
Crucero el Hierro|Villa Clara|22.46437|-80.11599|0
Cruz|Villa Clara|22.81667|-80.23333|0
Cuatro Caminos|Villa Clara|22.92375|-80.42299|0
Cuatro Caminos|Villa Clara|22.95843|-80.56949|0
Cuatro Caminos|Villa Clara|22.60731|-79.8424|0
Cuatro Caminos|Villa Clara|22.3525|-79.80061|0
Cuatro Caminos|Villa Clara|22.46657|-80.01508|0
Cuatro Hermanos|Villa Clara|22.56667|-79.73333|0
Cuba Libre|Villa Clara|22.65459|-80.48648|0
Cumbre|Villa Clara|22.29471|-79.68221|0
Cuota|Villa Clara|22.78333|-79.96667|0
Cupido|Villa Clara|22.38333|-79.95|0
Cupido|Villa Clara|22.40194|-79.49995|0
Cura|Villa Clara|22.78333|-80.21667|0
Curamagüey|Villa Clara|22.31886|-79.96569|0
Curbelo|Villa Clara|22.23684|-79.68606|0
Córdova|Villa Clara|22.95|-80.61667|0
Defensa|Villa Clara|22.60915|-80.30631|0
Delgado|Villa Clara|22.23333|-79.35|0
Delicias|Villa Clara|22.56667|-80.36667|0
Delicias|Villa Clara|22.53333|-79.9|0
Delicias|Villa Clara|22.46667|-80.11667|0
Delicias|Villa Clara|22.47332|-80.18149|0
Delta|Villa Clara|22.83589|-80.05337|0
Desiderio|Villa Clara|22.5|-79.48333|0
Desvío|Villa Clara|22.75241|-80.08105|0
Diez de Octubre|Villa Clara|22.37601|-80.12466|0
Digna|Villa Clara|22.66169|-80.49594|0
Dolores|Villa Clara|22.47585|-80.01608|0
Dolores|Villa Clara|22.78333|-80.28333|0
Dolores|Villa Clara|22.70861|-80.10944|0
Dolores|Villa Clara|22.5|-79.7|0
Dolores|Villa Clara|22.45|-79.81667|0
Dolores|Villa Clara|22.43182|-79.42798|0
Dolores|Villa Clara|22.61111|-80.1686|0
Dolores|Villa Clara|22.42802|-79.43021|0
Dolores Jabonillar|Villa Clara|22.43381|-80.11378|0
Dolorita|Villa Clara|22.55037|-79.69042|0
Dora|Villa Clara|22.60222|-79.95334|0
Dos Amigos|Villa Clara|22.58021|-79.95341|0
Dos Amigos|Villa Clara|22.78743|-79.90277|0
Dos Hermanas|Villa Clara|22.59888|-79.90081|0
Dos Hermanas|Villa Clara|22.59829|-79.90483|0
Dos Hermanas|Villa Clara|22.50865|-80.14808|0
Dos Hermanas|Villa Clara|22.45|-79.95|0
Dos Hermanos|Villa Clara|22.69|-80.09722|0
Dos Hermanos|Villa Clara|22.55|-79.75|0
Dos Hermanos|Villa Clara|22.685|-79.65611|0
Dos Hermanos|Villa Clara|22.51667|-79.65|0
Dos Marías|Villa Clara|22.68333|-80.4|0
Dos Ríos|Villa Clara|22.65|-80.01667|0
Dos Ríos|Villa Clara|22.20077|-79.58512|0
Dos Ríos|Villa Clara|22.7021|-80.30755|0
Dos Sierras|Villa Clara|22.34411|-79.48675|0
Dulce María|Villa Clara|22.27955|-79.35717|0
Díaz|Villa Clara|22.91667|-80.66667|0
Díaz|Villa Clara|22.78333|-80.25|0
El Amparo|Villa Clara|22.4524|-79.83675|0
El Bagá|Villa Clara|22.16332|-79.79535|0
El Barro|Villa Clara|22.452|-79.81695|0
El Bijo|Villa Clara|22.3|-79.35|0
El Bosque|Villa Clara|22.48629|-79.74068|0
El Botín|Villa Clara|22.69623|-80.05283|0
El Brillante|Villa Clara|22.29601|-80.01293|0
El Cacique|Villa Clara|22.6|-80.5|0
El Cafetal|Villa Clara|22.36892|-79.52906|0
El Caney|Villa Clara|22.18595|-79.8427|0
El Capitolio|Villa Clara|22.38333|-79.83333|0
El Carmen|Villa Clara|22.4333|-79.93333|0
El Carril|Villa Clara|22.29677|-80.12263|0
El Castillito|Villa Clara|21.92676|-80.02034|0
El Cedro|Villa Clara|22.82554|-80.37245|0
El Cerrito|Villa Clara|22.61931|-80.21398|0
El Chalet|Villa Clara|22.48028|-79.62511|0
El Chivo|Villa Clara|22.57123|-79.90192|0
El Claro|Villa Clara|22.32164|-79.45661|0
El Cocal|Villa Clara|22.25001|-79.77193|0
El Coco|Villa Clara|22.57288|-80.00695|0
El Coco|Villa Clara|22.3425|-80.12402|0
El Colorado|Villa Clara|22.50089|-80.20376|0
El Colorado|Villa Clara|22.80726|-80.57227|0
El Compás|Villa Clara|22.33333|-80.0|0
El Conde|Villa Clara|22.87672|-80.28976|0
El Copey|Villa Clara|22.31872|-79.67729|0
El Corojo|Villa Clara|22.36667|-80.01667|0
El Corte|Villa Clara|22.58333|-80.0|0
El Crucero|Villa Clara|22.50274|-79.48201|0
El Cubano|Villa Clara|22.53347|-79.81651|0
El Cupey|Villa Clara|22.83333|-80.28333|0
El Cupey|Villa Clara|22.28737|-80.11927|0
El Diamante|Villa Clara|22.49957|-80.11692|0
El Dorado|Villa Clara|22.89852|-80.04839|0
El Duque|Villa Clara|22.64803|-80.3273|0
El Entronque|Villa Clara|22.54972|-80.02972|0
El Felipe|Villa Clara|22.71267|-79.86235|0
El Frasco|Villa Clara|22.6618|-80.08856|0
El Gigante|Villa Clara|22.42847|-79.91997|0
El Guayabo|Villa Clara|22.05|-80.06667|0
El Guía|Villa Clara|22.56667|-79.76667|0
El Hogar|Villa Clara|22.4339|-79.55661|0
El Indio|Villa Clara|22.64678|-80.01124|0
El Jagüey|Villa Clara|22.53185|-80.3813|0
El Jardín|Villa Clara|22.45602|-79.93265|0
El Jato|Villa Clara|22.63333|-79.61667|0
El Jiquí|Villa Clara|22.58333|-80.46667|0
El Jobo|Villa Clara|22.71221|-79.79969|0
El Junco|Villa Clara|22.4|-80.06667|0
El Junco|Villa Clara|22.3046|-79.50765|0
El Llano|Villa Clara|22.37103|-79.51426|0
El Majá|Villa Clara|22.19242|-79.58513|0
El Mamey|Villa Clara|22.4041|-79.73674|0
El Mamey|Villa Clara|22.55416|-79.70596|0
El Mamey|Villa Clara|22.33333|-79.71667|0
El Mamey|Villa Clara|22.75793|-80.11402|0
El Mamey|Villa Clara|22.46757|-79.92211|0
El Mamey|Villa Clara|22.32283|-79.41578|0
El Mamey|Villa Clara|22.52181|-80.14463|0
El Mamey Ciento Veinte|Villa Clara|22.37838|-80.0148|0
El Mango|Villa Clara|22.6|-79.85|0
El Mango|Villa Clara|22.56667|-79.81667|0
El Mango|Villa Clara|22.51667|-79.71667|0
El Mango|Villa Clara|22.50007|-80.08922|0
El Manguito|Villa Clara|22.14164|-79.83031|0
El Marino|Villa Clara|22.10937|-79.92408|0
El Mejicano|Villa Clara|22.88333|-80.35|0
El Mogote|Villa Clara|22.81811|-80.15842|0
El Mosquito|Villa Clara|22.60407|-79.86936|0
El Mosquito|Villa Clara|22.60265|-79.83325|0
El Naranjo|Villa Clara|22.00509|-79.91519|0
El Negrito|Villa Clara|22.14591|-79.96069|0
El Níspero|Villa Clara|22.47053|-79.70195|0
El Palmar|Villa Clara|22.65049|-79.72861|0
El Paraíso|Villa Clara|22.3909|-79.53499|0
El Pelao|Villa Clara|22.28333|-79.93333|0
El Perico|Villa Clara|22.58984|-79.78483|0
El Pesquero|Villa Clara|22.4|-79.52372|0
El Pilar|Villa Clara|22.90117|-80.40327|0
El Pilar|Villa Clara|22.40315|-79.59031|0
El Piojillo|Villa Clara|22.35451|-80.0881|0
El Piñal|Villa Clara|22.50109|-79.98834|0
El Piñón|Villa Clara|22.82222|-80.31516|0
El Plátano|Villa Clara|22.2066|-80.03212|0
El Polito|Villa Clara|22.258|-80.10755|0
El Porvenir|Villa Clara|22.23441|-80.07477|0
El Progreso|Villa Clara|22.59611|-79.87142|0
El Progreso|Villa Clara|22.42378|-80.12019|0
El Purial|Villa Clara|22.55152|-79.745|0
El Purio|Villa Clara|22.67303|-79.87122|0
El Queso|Villa Clara|22.27962|-79.9735|0
El Quirro|Villa Clara|22.08255|-79.94986|0
El Retiro|Villa Clara|22.82127|-80.62692|0
El Roble|Villa Clara|22.30235|-80.0218|0
El Rodeo|Villa Clara|22.61667|-79.75|0
El Roque|Villa Clara|22.62418|-80.39986|0
El Rosario|Villa Clara|22.29416|-79.9901|0
El Rosario|Villa Clara|22.51081|-80.06316|0
El Rosario|Villa Clara|22.52303|-79.95255|0
El Saltico|Villa Clara|21.96667|-80.05|0
El Salto|Villa Clara|22.99583|-80.53944|0
El Salto del Hanabanilla|Villa Clara|22.09542|-80.06577|0
El Santo|Villa Clara|22.70875|-79.68479|0
El Silencio|Villa Clara|22.42838|-80.06324|0
El Suspiro|Villa Clara|22.67942|-80.37457|0
El Tamarindo|Villa Clara|22.39742|-80.1655|0
El Tambor|Villa Clara|22.45|-79.96667|0
El Trapiche|Villa Clara|22.45738|-80.10964|0
El Triángulo|Villa Clara|22.78142|-79.90584|0
El Triángulo|Villa Clara|22.28697|-79.94308|0
El Vaquerito|Villa Clara|22.63565|-79.947|0
El Vesubio|Villa Clara|22.85|-80.65|0
Elena|Villa Clara|22.26667|-79.4|0
Elisea|Villa Clara|22.48333|-79.66667|0
Embarcadero|Villa Clara|22.67014|-79.7236|0
Emilio Córdova|Villa Clara|22.74338|-79.75654|0
Empalme|Villa Clara|22.61832|-80.30755|0
Encrucijada|Villa Clara|22.61775|-79.86495|26155
Enriqueta|Villa Clara|22.81398|-80.37853|0
Entronque de Cumbre|Villa Clara|22.29394|-79.67144|0
Entronque de Vueltas|Villa Clara|22.47338|-79.68664|0
Escambray|Villa Clara|22.39636|-79.94846|0
Espejo|Villa Clara|22.18333|-80.01667|0
Esperanza|Villa Clara|22.88333|-80.36667|0
Esperanza|Villa Clara|22.86904|-80.27831|0
Esperanza|Villa Clara|22.55|-79.71667|0
Esperanza|Villa Clara|22.46667|-80.0|0
Esperanza|Villa Clara|22.43333|-79.83333|0
Esperanza|Villa Clara|22.33333|-80.05|0
Esperanza|Villa Clara|22.44649|-80.09644|10462
Esperanza|Villa Clara|22.55611|-80.03556|0
Espinal|Villa Clara|22.66609|-80.33228|0
Espinosa|Villa Clara|22.53333|-79.7|0
Esquina de Bernia|Villa Clara|22.33333|-80.01667|0
Estancia Vieja|Villa Clara|22.52708|-79.90316|0
Estancia Vieja|Villa Clara|22.38031|-79.8546|0
Estrella Vieja|Villa Clara|22.7182|-79.71569|0
Eucalipto|Villa Clara|22.01498|-79.99602|0
Eureka|Villa Clara|22.59098|-80.27609|0
Eva|Villa Clara|22.38333|-79.68333|0
Facultad de Montaña|Villa Clara|21.9235|-80.02539|0
Falcón|Villa Clara|22.35551|-79.76632|0
Falero|Villa Clara|22.27085|-79.53196|0
Felicidad|Villa Clara|22.74879|-80.32522|0
Fernández|Villa Clara|22.86667|-80.35|0
Ferreiro|Villa Clara|22.91667|-80.36667|0
Ferrer|Villa Clara|22.68333|-79.7|0
Fidencia|Villa Clara|22.35|-79.65|0
Filipinas|Villa Clara|22.66861|-80.37726|0
Finca el Rincón|Villa Clara|22.57336|-79.79932|102
Flor|Villa Clara|22.38116|-79.66476|0
Flor de Cuba|Villa Clara|22.84247|-80.22674|0
Flor de Mata|Villa Clara|22.6|-80.0|0
Florida|Villa Clara|22.33333|-80.15|0
Floridanos|Villa Clara|22.39608|-79.65618|0
Fortuna|Villa Clara|22.91667|-80.03333|0
Fortuna|Villa Clara|22.43333|-79.95|0
Fortuna|Villa Clara|22.26668|-80.10151|0
Francisco Pérez|Villa Clara|22.3546|-79.59683|0
Frank País|Villa Clara|22.11343|-79.78047|0
Frank País|Villa Clara|22.49531|-79.91363|0
Fraternidad|Villa Clara|22.83333|-80.63333|0
Frescura|Villa Clara|22.55577|-79.61257|0
Fuente Mojido|Villa Clara|22.5|-79.48333|0
Fulla Honda|Villa Clara|22.24404|-79.72419|0
Fusté|Villa Clara|22.45|-79.8|0
Fusté|Villa Clara|22.47767|-79.8011|131
Fénix|Villa Clara|22.5|-79.7|0
Fénix|Villa Clara|22.46667|-79.68333|0
Gavilanes|Villa Clara|22.8268|-80.53719|0
General Carrillo|Villa Clara|22.26417|-79.39969|0
George Washington|Villa Clara|22.59801|-80.31392|0
Gerónimo Veitía|Villa Clara|22.24697|-79.93446|0
Gesoria|Villa Clara|22.71667|-79.68464|0
Gomera|Villa Clara|22.38333|-80.16667|0
Granadillo|Villa Clara|22.27507|-79.58549|0
Granja Perotty|Villa Clara|22.19117|-79.55625|0
Graziella|Villa Clara|22.9|-80.36667|0
Guabina|Villa Clara|22.22115|-79.96698|0
Guadalupe|Villa Clara|22.61667|-79.83333|0
Guadalupe|Villa Clara|22.42177|-79.60366|0
Guajabana|Villa Clara|22.45821|-79.47094|0
Guajén|Villa Clara|22.57709|-79.777|0
Guamá|Villa Clara|22.56833|-79.93028|0
Guanabanabo|Villa Clara|22.54239|-79.58631|0
Guani|Villa Clara|22.45579|-79.43712|0
Guanábana|Villa Clara|22.10417|-80.03194|0
Guaracabulla|Villa Clara|22.25958|-79.73785|0
Guayabal|Villa Clara|22.49868|-80.14569|0
Guayabal|Villa Clara|22.00757|-79.98165|0
Guayabo Nuevo|Villa Clara|22.82457|-80.42442|0
Guayabo Nuevo|Villa Clara|22.69083|-79.97333|0
Guayabo Viejo|Villa Clara|22.66112|-79.94745|0
Guayacán|Villa Clara|22.2|-79.55|0
Guayo|Villa Clara|22.33551|-80.15098|0
Gueiva|Villa Clara|22.36035|-79.45165|0
Guerrero|Villa Clara|22.54504|-79.77668|0
Guerrillero Heroico|Villa Clara|22.87778|-80.42222|0
Guillermo Llabre|Villa Clara|22.86369|-80.63197|0
Guzmán|Villa Clara|22.3672|-80.00889|0
Güines|Villa Clara|22.84918|-80.25015|0
Güines|Villa Clara|22.84926|-80.24972|0
Güinía de Miranda|Villa Clara|22.04705|-79.86277|0
Hacienda Ganadera|Villa Clara|22.88333|-80.06667|0
Hatillo|Villa Clara|22.50823|-80.00202|0
Heriberto Duquesne|Villa Clara|22.38272|-79.49605|0
Hermanos Ameijeiras|Villa Clara|22.31745|-79.58901|0
Hermanos Barro|Villa Clara|22.83333|-80.25|0
Hermanos Toledo|Villa Clara|22.81667|-80.05|0
Hernando|Villa Clara|22.2523|-79.68607|0
Hierro|Villa Clara|22.31667|-80.11667|0
Higinia|Villa Clara|22.2525|-79.73383|0
Hilda|Villa Clara|22.58333|-79.78333|0
Horno del Cal|Villa Clara|22.41667|-79.51667|0
Horqueta|Villa Clara|22.42925|-80.18173|0
Hortelano Dos|Villa Clara|22.19541|-79.50387|0
Hoyo de Manicaragua|Villa Clara|22.16012|-80.05985|0
Hoyo la Mina|Villa Clara|22.38333|-79.58333|0
Humberto|Villa Clara|22.46667|-79.65|0
Ifraín Alfonso|Villa Clara|22.37704|-80.1945|0
Ilarreyes|Villa Clara|22.6685|-79.93083|0
Independencia|Villa Clara|22.08915|-79.89463|0
Independiente|Villa Clara|22.66667|-79.71667|0
Ingenito|Villa Clara|22.17182|-79.54921|0
Invernadero|Villa Clara|22.43985|-79.86616|0
Isabela de Sagua|Villa Clara|22.93871|-80.01214|3187
Islote Cafetal|Villa Clara|22.55138|-80.09684|0
Islote La Panchita|Villa Clara|22.92976|-80.42419|0
Itabito|Villa Clara|22.68333|-79.78333|0
Jagüey|Villa Clara|22.78333|-80.01667|0
Jagüey|Villa Clara|22.22898|-79.54019|0
Jagüeyes|Villa Clara|22.3|-79.71667|0
Jagüeyes Abajo|Villa Clara|22.31908|-79.71791|0
Jagüeyes Arriba|Villa Clara|22.27404|-79.74243|0
Jaramillo|Villa Clara|22.06847|-79.78404|0
Jaramillo|Villa Clara|22.06667|-79.77917|0
Jaricó|Villa Clara|22.7|-79.78333|0
Jaricó|Villa Clara|22.61667|-79.76667|0
Jesús Menéndez|Villa Clara|22.29178|-79.91217|0
Jesús Menéndez|Villa Clara|22.06054|-79.89227|0
Jibacoa|Villa Clara|22.01793|-79.98883|0
Jibas|Villa Clara|22.85|-80.23333|0
Jicarita|Villa Clara|22.51993|-80.07177|0
Jicotea|Villa Clara|22.78333|-80.26667|0
Jicotea|Villa Clara|22.51846|-80.16254|0
Jicotea|Villa Clara|22.1607|-80.05258|0
Jinaguayabo|Villa Clara|22.5401|-79.54677|0
Jiquiabo|Villa Clara|22.68958|-80.39671|0
Jiquial|Villa Clara|22.56667|-79.6|0
Jiquí|Villa Clara|22.72373|-80.43732|0
Joaquín Mariano|Villa Clara|22.4205|-80.04736|0
Jobero|Villa Clara|22.69946|-80.45685|0
Jomolga|Villa Clara|22.85|-80.65|0
Jorobada|Villa Clara|22.26201|-80.05823|0
Josefita|Villa Clara|22.78333|-80.4|0
José Antonio|Villa Clara|22.56667|-79.75|0
José Antonio Echeverría|Villa Clara|22.21528|-79.76617|0
José María Pérez|Villa Clara|22.43588|-79.68261|0
José René Riquelme|Villa Clara|22.82852|-80.33423|0
Jova|Villa Clara|22.68333|-79.9|0
Juan Francisco Aro|Villa Clara|22.53613|-79.90356|0
Juan Pedro Carbó Serviá|Villa Clara|22.35824|-79.65756|0
Juancito Martínez|Villa Clara|22.15966|-79.56043|0
Juanillo|Villa Clara|22.67101|-80.04974|0
Juanillo|Villa Clara|22.4654|-79.63219|0
Julio Pino Machado|Villa Clara|22.13598|-79.953|0
Julián Grimau|Villa Clara|22.45662|-80.00974|0""",
        """Jumagua|Villa Clara|22.80648|-80.124|0
Jumagua|Villa Clara|22.76667|-80.05|0
Jutiero|Villa Clara|22.608|-79.7221|0
Jícara|Villa Clara|22.53333|-80.06667|0
Júcaro|Villa Clara|22.89757|-80.09285|0
Júcaro|Villa Clara|22.5202|-79.66164|0
La Abeja|Villa Clara|22.45|-79.95|0
La Aguadita|Villa Clara|22.683|-80.33472|0
La Aida|Villa Clara|22.1794|-80.096|0
La Algarroba|Villa Clara|22.44433|-79.70096|0
La Andreíta|Villa Clara|22.71667|-79.98333|0
La Anita|Villa Clara|22.45|-79.96667|0
La Arboleda|Villa Clara|22.56722|-80.22885|0
La Asunción|Villa Clara|22.35|-79.66667|0
La Aurora|Villa Clara|22.76667|-79.95|0
La Aurora|Villa Clara|22.38748|-79.72562|0
La Bajada|Villa Clara|22.44876|-79.59751|0
La Baluja|Villa Clara|22.5165|-80.19123|0
La Bandolera|Villa Clara|21.95|-80.03333|0
La Calera|Villa Clara|22.42248|-79.51998|0
La Camelia|Villa Clara|22.52667|-80.11662|0
La Campa|Villa Clara|22.35536|-80.14867|0
La Campana|Villa Clara|22.15757|-80.0683|0
La Caoba|Villa Clara|22.56676|-80.38917|0
La Caridad|Villa Clara|22.6|-79.7|0
La Caridad|Villa Clara|22.56126|-79.88378|0
La Caridad|Villa Clara|22.51667|-79.95|0
La Caridad|Villa Clara|22.41667|-79.86667|0
La Caridad|Villa Clara|22.36667|-79.48333|0
La Caridad|Villa Clara|22.31667|-80.13333|0
La Caridad|Villa Clara|22.3|-80.15|0
La Caridad|Villa Clara|22.26667|-79.75|0
La Caridad|Villa Clara|22.91826|-80.41171|0
La Caridad|Villa Clara|22.56796|-80.16915|0
La Caridad|Villa Clara|22.66861|-79.96099|0
La Caridad Dos|Villa Clara|22.46605|-79.93552|0
La Caridad Dos|Villa Clara|22.46589|-79.93482|0
La Carmita|Villa Clara|22.4262|-80.05087|0
La Carranchola|Villa Clara|22.15402|-79.99525|0
La Casualidad|Villa Clara|22.65|-80.08333|0
La Catalina|Villa Clara|22.56667|-79.8|0
La Cañada Placeres|Villa Clara|22.81667|-80.26667|0
La Ceiba|Villa Clara|22.68333|-79.68333|0
La Ceiba|Villa Clara|22.6|-79.78333|0
La Ceiba|Villa Clara|22.41667|-79.56667|0
La Ceiba|Villa Clara|22.3|-80.16667|0
La Ceja|Villa Clara|22.21729|-79.68946|0
La Chorrera|Villa Clara|22.5315|-80.1869|0
La Colorada|Villa Clara|22.48807|-79.89928|0
La Concepción|Villa Clara|22.45|-79.98333|0
La Conchita|Villa Clara|22.94694|-80.46944|0
La Conchita|Villa Clara|22.35|-80.01667|0
La Conchita|Villa Clara|22.30051|-79.52773|0
La Corona|Villa Clara|22.36978|-79.83393|0
La Corúa|Villa Clara|22.00969|-79.84469|0
La Criolla|Villa Clara|22.55865|-80.19581|0
La Cruz|Villa Clara|22.43821|-80.1961|0
La Cruz|Villa Clara|22.43959|-80.19059|0
La Cubana|Villa Clara|22.39773|-79.75293|0
La Cubana|Villa Clara|22.81619|-80.29621|0
La Cubana Uno|Villa Clara|22.81759|-80.30078|0
La Cucaracha|Villa Clara|22.16829|-80.03841|0
La Culebra|Villa Clara|22.31712|-79.42552|0
La Derecha|Villa Clara|22.28257|-80.04619|0
La Doncella|Villa Clara|22.56667|-79.8|0
La Duda|Villa Clara|22.67639|-80.05083|0
La Elvira|Villa Clara|22.25876|-79.36514|0
La Encarnación|Villa Clara|22.53333|-79.68333|0
La Encrucijada|Villa Clara|22.40056|-80.05528|0
La Encrucijada|Villa Clara|22.4|-80.11667|0
La Esperanza|Villa Clara|22.76667|-80.16667|0
La Esperanza|Villa Clara|22.5|-79.76667|0
La Esperanza|Villa Clara|22.61362|-79.67318|0
La Esperanza|Villa Clara|22.10378|-79.7956|0
La Esquina|Villa Clara|22.12012|-79.76724|0
La Estrella|Villa Clara|22.38333|-80.15|0
La Estrella|Villa Clara|22.45789|-79.98588|0
La Fe|Villa Clara|22.68861|-80.19778|0
La Flora|Villa Clara|22.53333|-79.8|0
La Fortuna|Villa Clara|22.71667|-79.86667|0
La Fortuna|Villa Clara|22.47225|-79.91239|0
La Fé|Villa Clara|22.28586|-79.37347|0
La Gloria|Villa Clara|22.59263|-79.71364|0
La Gomera|Villa Clara|22.42081|-79.72375|0
La Gran Señora|Villa Clara|22.41609|-79.92701|0
La Granja|Villa Clara|22.06731|-79.98244|0
La Grima|Villa Clara|22.23873|-79.61557|0
La Guasasa|Villa Clara|22.22992|-79.78697|0
La Guayaba|Villa Clara|22.47946|-79.92182|0
La Guinea|Villa Clara|22.50284|-79.70171|0
La Gía|Villa Clara|22.58543|-79.98841|0
La Güira|Villa Clara|22.62633|-80.55108|0
La Jagua|Villa Clara|22.86124|-80.52129|0
La Jagua|Villa Clara|22.70014|-80.36238|0
La Josefa|Villa Clara|22.6|-79.83333|0
La Juanita|Villa Clara|22.61765|-80.09542|0
La Juanita|Villa Clara|22.27014|-80.11773|0
La Juanita|Villa Clara|22.62814|-80.18063|0
La Julia|Villa Clara|22.43038|-79.6339|0
La Laguna|Villa Clara|22.5|-79.48333|0
La Lebiza|Villa Clara|22.56398|-79.81262|0
La Levisa|Villa Clara|22.56667|-79.81667|0
La Lima|Villa Clara|22.4|-79.48333|0
La Lima|Villa Clara|22.35|-79.41667|0
La Lima|Villa Clara|22.10563|-80.03221|0
La Lima|Villa Clara|22.39743|-79.49436|0
La Lolita|Villa Clara|22.45|-79.96667|0
La Lolita|Villa Clara|22.45|-79.93333|0
La Loma|Villa Clara|22.67017|-80.45007|0
La Loma|Villa Clara|22.51769|-79.90361|0
La Lucha|Villa Clara|22.63333|-80.1|0
La Lucha|Villa Clara|22.45|-79.9|0
La Luisa|Villa Clara|22.8|-80.35|0
La Luisa|Villa Clara|22.80295|-80.33718|0
La Luisa|Villa Clara|22.57082|-79.69717|0
La Luz|Villa Clara|22.52513|-79.79765|733
La Macagua|Villa Clara|22.15435|-80.09142|0
La Majagua|Villa Clara|22.41502|-80.19021|0
La Manigua|Villa Clara|22.21891|-79.79417|0
La Mano|Villa Clara|22.5|-79.76667|0
La Margarita|Villa Clara|22.49437|-79.89405|0
La Margarita|Villa Clara|22.65869|-80.42638|0
La María|Villa Clara|22.37241|-79.88505|0
La Matilde|Villa Clara|22.44037|-80.17533|0
La Matilde|Villa Clara|22.484|-79.73325|0
La Matilde|Villa Clara|22.46667|-79.71667|0
La Miriam|Villa Clara|22.64264|-80.47438|0
La Movida|Villa Clara|22.40552|-79.88385|0
La Moza|Villa Clara|22.16827|-80.02755|0
La Nueva Isabela|Villa Clara|22.85239|-80.06991|0
La Ofelia|Villa Clara|22.87535|-80.15427|0
La Paila|Villa Clara|22.66667|-80.48333|0
La Palma|Villa Clara|22.63333|-79.75|0
La Palma|Villa Clara|22.56667|-79.75|0
La Palma Dos|Villa Clara|22.6483|-79.84007|0
La Panchita|Villa Clara|22.94224|-80.41793|0
La Panchita|Villa Clara|22.7|-79.96667|0
La Panchita|Villa Clara|22.61667|-80.28333|0
La Panchita|Villa Clara|22.58333|-80.01667|0
La Panchita|Villa Clara|22.38483|-79.68796|0
La Pastora|Villa Clara|22.2969|-79.55639|0
La Pedrera|Villa Clara|22.58016|-79.72537|0
La Perla|Villa Clara|22.57007|-79.63015|0
La Peña|Villa Clara|22.39532|-80.02786|0
La Picadora|Villa Clara|22.50003|-79.9946|0
La Piedra|Villa Clara|22.58333|-79.78333|0
La Piedra|Villa Clara|22.11602|-79.97815|0
La Piedra|Villa Clara|22.91127|-80.36612|0
La Piedra|Villa Clara|22.79037|-80.48486|0
La Piedra|Villa Clara|22.27066|-79.35579|0
La Popular|Villa Clara|22.43655|-79.93761|0
La Pulga|Villa Clara|22.40035|-80.05137|0
La Puntilla|Villa Clara|22.70511|-79.66862|0
La Purísima|Villa Clara|22.4061|-80.0452|0
La Quinta|Villa Clara|22.58333|-79.81667|0
La Quinta|Villa Clara|22.50881|-79.76136|0
La Ramona|Villa Clara|22.29421|-80.10019|0
La Rana|Villa Clara|22.36667|-79.71667|0
La Redonda|Villa Clara|22.26271|-79.45206|0
La Redonda|Villa Clara|22.68333|-80.46667|0
La Retenida|Villa Clara|22.33333|-79.66667|0
La Rosa|Villa Clara|22.5168|-79.93333|0
La Rosita|Villa Clara|22.75923|-80.00786|0
La Rosita|Villa Clara|22.14611|-80.07222|0
La Rubia|Villa Clara|22.78085|-80.08207|0
La Sabana|Villa Clara|22.59462|-79.72392|0
La Sierra|Villa Clara|22.60268|-79.80424|0
La Sierra|Villa Clara|22.59053|-79.61629|0
La Sierra|Villa Clara|22.23333|-79.36667|0
La Sierra|Villa Clara|22.84019|-80.55842|0
La Sierra Vieja|Villa Clara|22.65|-79.65|0
La Sierrita|Villa Clara|22.65184|-80.45159|0
La Siguanea|Villa Clara|22.06667|-80.06667|0
La Siguapa|Villa Clara|22.24411|-79.54934|0
La Sociedad|Villa Clara|22.26167|-79.88417|0
La Soria|Villa Clara|22.8375|-80.43333|0
La Tasajera|Villa Clara|22.70139|-80.41722|0
La Tenería|Villa Clara|22.37639|-79.56453|0
La Trampa|Villa Clara|22.3|-79.4|0
La Trocha|Villa Clara|22.91972|-80.46444|0
La Trocha|Villa Clara|22.79033|-80.16487|0
La Unión|Villa Clara|22.5|-79.75|0
La Unión|Villa Clara|22.46667|-79.91667|0
La Vallita|Villa Clara|22.3553|-79.74433|0
La Veguita|Villa Clara|22.38333|-79.81667|0
La Virgen de la Caridad|Villa Clara|22.41667|-79.83333|0
La Viuda|Villa Clara|22.81039|-80.28467|0
La Viña|Villa Clara|22.46547|-79.84286|0
La Yagua|Villa Clara|22.44505|-79.71517|0
La Yaya|Villa Clara|22.27263|-80.01214|0
La Yuca|Villa Clara|22.32095|-79.60429|0
Laberinto-Laportilla|Villa Clara|22.82415|-80.17409|0
Lago|Villa Clara|22.7|-79.7|0
Laguna|Villa Clara|22.49113|-79.71837|0
Lagunita|Villa Clara|22.34863|-79.54047|0
Las Aguas|Villa Clara|22.16667|-80.01667|0
Las Angustias|Villa Clara|22.25|-79.48333|0
Las Bocas|Villa Clara|22.63206|-79.75215|0
Las Bocas|Villa Clara|22.25305|-79.51016|0
Las Breas|Villa Clara|22.41737|-79.75973|0
Las Cajas|Villa Clara|22.1675|-79.8117|0
Las Calabazas|Villa Clara|22.01271|-79.82589|0
Las Casimbas|Villa Clara|22.54641|-80.18359|0
Las Cañas|Villa Clara|22.05|-79.8|0
Las Coloradas|Villa Clara|22.37968|-79.56365|0
Las Cuevas|Villa Clara|22.55|-79.88333|0
Las Delicias|Villa Clara|22.41667|-79.88333|0
Las Delicias|Villa Clara|22.57636|-80.33607|0
Las Glorias|Villa Clara|22.60385|-80.22303|0
Las Glorias|Villa Clara|22.31305|-79.95122|0
Las Glorias|Villa Clara|22.31401|-79.94928|0
Las Guásimas|Villa Clara|22.48333|-80.13333|0
Las Lajas|Villa Clara|22.51667|-79.66667|0
Las Lajitas|Villa Clara|22.03|-79.8243|0
Las Lechugas|Villa Clara|22.46426|-79.60468|0
Las Maderas|Villa Clara|22.62582|-80.41238|0
Las Maravillas|Villa Clara|22.58333|-79.73333|0
Las Martinas|Villa Clara|22.28333|-80.05|0
Las María|Villa Clara|22.22292|-79.60683|0
Las Marías|Villa Clara|22.55|-80.0|0
Las Marías|Villa Clara|22.51667|-79.75|0
Las Mercedes|Villa Clara|22.51667|-79.98333|0
Las Mercedes|Villa Clara|22.60965|-79.95557|0
Las Mercedes|Villa Clara|22.54647|-79.84245|0
Las Mercedes|Villa Clara|22.97056|-80.505|0
Las Mercedes Uno|Villa Clara|22.56493|-80.09015|0
Las Minas|Villa Clara|22.73333|-79.98333|0
Las Minas|Villa Clara|22.46727|-79.93067|0
Las Minas|Villa Clara|22.44413|-79.8543|0
Las Minas|Villa Clara|22.21325|-80.08167|0
Las Minas|Villa Clara|22.41049|-80.02254|0
Las Minas|Villa Clara|22.30939|-79.69766|0
Las Miravillas|Villa Clara|22.98333|-79.98333|0
Las Nieves|Villa Clara|22.6601|-80.17709|0
Las Nieves|Villa Clara|22.66056|-80.17742|0
Las Nueces|Villa Clara|22.2462|-79.79619|0
Las Palmas|Villa Clara|22.94417|-80.47861|0
Las Palmas|Villa Clara|22.40388|-79.92204|0
Las Piedras|Villa Clara|22.54639|-80.18278|0
Las Piedras|Villa Clara|22.53333|-79.9|0
Las Piedras|Villa Clara|22.43333|-79.93333|0
Las Pozas De Blanquizar|Villa Clara|22.55|-79.91667|0
Las Puntas|Villa Clara|22.22539|-79.75754|0
Las Torres|Villa Clara|22.26571|-80.04249|0
Lealtad|Villa Clara|22.63333|-80.3|0
Levisa|Villa Clara|22.30144|-79.40062|0
Liberación|Villa Clara|22.26895|-79.64001|0
Libertad o Muerte|Villa Clara|22.18542|-79.83118|0
Linares|Villa Clara|22.63333|-79.95|0
Llega y Pon de Mata|Villa Clara|22.63944|-79.90556|0
Lobatón|Villa Clara|22.4441|-79.64824|0
Loma Juan Pérez|Villa Clara|22.42663|-79.67959|0
Loma de Mujica|Villa Clara|22.55391|-79.63554|0
Loma de Ramón|Villa Clara|22.41052|-79.55945|0
Loma del Mango|Villa Clara|22.61667|-79.88333|0
Lombo|Villa Clara|22.81667|-80.56667|0
Longa|Villa Clara|22.78333|-80.3|0
Los Canarreos|Villa Clara|22.02941|-79.88182|0
Los Cocos|Villa Clara|22.55|-79.58333|0
Los Cocos|Villa Clara|22.53369|-79.54202|0
Los Cocos|Villa Clara|22.27487|-79.93089|0
Los Cocos|Villa Clara|22.51993|-79.89985|0
Los Cujes|Villa Clara|22.51667|-80.18333|0
Los Guerra|Villa Clara|22.46554|-79.98828|0
Los Güiros|Villa Clara|22.45501|-79.87066|0
Los Maestros|Villa Clara|22.46667|-79.68333|0
Los Mameyes|Villa Clara|22.445|-79.98|0
Los Mangos|Villa Clara|22.35794|-79.51299|0
Los Marcelos|Villa Clara|22.59444|-80.29169|0
Los Martínez|Villa Clara|22.57667|-79.64806|0
Los Millares|Villa Clara|22.22261|-79.99635|0
Los Mudos|Villa Clara|22.81667|-80.28333|0
Los Paragüitas|Villa Clara|22.45854|-79.85588|0
Los Pinos|Villa Clara|22.68924|-80.10539|0
Los Rincones|Villa Clara|22.63714|-80.32319|0
Los Roque|Villa Clara|22.4|-79.5|0
Los Ángeles|Villa Clara|22.65488|-79.99768|0
Lotería|Villa Clara|22.26556|-80.0761|0
Lucas|Villa Clara|22.9|-80.65|0
Lugo|Villa Clara|22.47897|-80.13046|0
Luis Arcos Bergnes|Villa Clara|22.35|-79.41667|0
Luis Arcos Bergnes|Villa Clara|22.50381|-79.81478|2279
Luis Arcos Bergnes|Villa Clara|22.57167|-79.80389|0
Luis Lara|Villa Clara|22.00176|-79.98106|0
Luisa|Villa Clara|22.57418|-79.76869|0
Lutgardita|Villa Clara|22.86877|-80.29896|0
López|Villa Clara|22.83333|-80.25|0
Maboa|Villa Clara|22.68292|-80.45026|0
Mabujina|Villa Clara|22.06436|-79.80184|0
Macagual|Villa Clara|22.60359|-79.69742|0
Macagual|Villa Clara|22.58072|-80.17451|0
Macagualito|Villa Clara|22.62058|-79.68971|0
Machado|Villa Clara|22.88333|-80.33333|0
Macum|Villa Clara|22.86982|-80.18446|0
Macías San Lázaro|Villa Clara|22.4|-79.81667|0
Magdalena|Villa Clara|22.56667|-80.16667|0
Maguaraya Arriba|Villa Clara|22.53658|-79.96887|0
Magueyes|Villa Clara|22.22982|-79.48112|0
Maguiro|Villa Clara|22.53333|-79.96667|0
Magüira|Villa Clara|22.22913|-79.68623|0
Majagua|Villa Clara|22.83333|-80.36667|0
Malezas|Villa Clara|22.47741|-79.91846|0
Malpáez|Villa Clara|22.76753|-80.17659|0
Mamey|Villa Clara|22.70389|-80.36361|0
Mamey|Villa Clara|22.54654|-79.99556|0
Manacal|Villa Clara|22.14205|-79.92996|0
Manacal|Villa Clara|22.81667|-80.23333|0
Manacal|Villa Clara|22.56667|-80.15|0
Manacal|Villa Clara|22.30733|-80.04038|0
Manacal|Villa Clara|22.14232|-79.93109|0
Manacas|Villa Clara|22.59919|-80.33649|0
Manajanabo|Villa Clara|22.38366|-79.81713|0
Manantiales|Villa Clara|22.67972|-80.14167|0
Manantiales|Villa Clara|22.00048|-80.01305|0
Manaquita|Villa Clara|22.46667|-79.5|0
Manaquita|Villa Clara|22.45|-79.51667|0
Manga Larga|Villa Clara|22.4|-79.6|0
Manga Larga|Villa Clara|22.70417|-80.30806|0
Manga Larga|Villa Clara|22.84331|-80.64555|0
Manga Larga|Villa Clara|22.47228|-79.91644|0
Manicaragua|Villa Clara|22.15021|-79.97867|41532
Manuelita Larrondo|Villa Clara|22.72209|-80.07491|0
Manzanares|Villa Clara|22.21381|-79.585|0
Manzanares|Villa Clara|22.55593|-79.9824|0
Mapule|Villa Clara|22.26667|-80.15|0
Marañón|Villa Clara|22.65492|-80.40099|0
Marcelo Salado|Villa Clara|22.50474|-79.49133|0
Margarita|Villa Clara|22.85099|-80.29465|0
Margarita|Villa Clara|22.7|-79.75|0
Mariana Grajales|Villa Clara|22.72694|-80.05328|0
Mariana Grajales|Villa Clara|22.72708|-80.05325|0
Maribona|Villa Clara|22.70655|-79.97913|0
Marlote y Quintana|Villa Clara|22.78333|-80.28333|0
Marlote y Quintero|Villa Clara|22.83333|-80.3|0
Martínez|Villa Clara|22.66667|-80.53333|0
Martínez|Villa Clara|22.81963|-80.21216|0
María Adela|Villa Clara|22.5|-79.7|0
María Antonia|Villa Clara|22.56667|-80.21667|0
María Arminda|Villa Clara|22.515|-79.93333|0
María Luisa|Villa Clara|22.39966|-79.60938|0
María Luisa|Villa Clara|22.60194|-79.95321|0
María Luisa|Villa Clara|22.69198|-79.70177|0
María Rodríguez|Villa Clara|22.21165|-79.92342|0
María Teresa|Villa Clara|22.58333|-79.58333|0
Mata|Villa Clara|22.62771|-79.93216|0
Mata Viejo|Villa Clara|22.61611|-79.96361|0
Mataguá|Villa Clara|22.23704|-79.99925|0
Mayoral|Villa Clara|22.66667|-79.73333|0
Melilla|Villa Clara|22.78333|-79.95|0
Mercedes|Villa Clara|22.83333|-80.36667|0
Mesonero|Villa Clara|22.76667|-80.33333|0
Mi Colonia|Villa Clara|22.36667|-79.98333|0
Micaelita|Villa Clara|22.45|-79.55|0
Miel|Villa Clara|22.4932|-79.59662|0
Miguel de Sol|Villa Clara|22.85|-80.11667|0
Miller|Villa Clara|22.36838|-79.79636|0
Mina Dolomita|Villa Clara|22.47467|-79.548|0
Minas Bajas|Villa Clara|22.20048|-79.85243|0
Minas Bajas|Villa Clara|22.2|-79.75|0
Minas Ricas|Villa Clara|22.18631|-79.86586|0
Mochita|Villa Clara|22.56667|-79.73333|0
Mondongo|Villa Clara|22.46338|-79.72819|0
Monte Alto|Villa Clara|22.68333|-79.78333|0
Monte Rubio|Villa Clara|22.38529|-80.1194|0
Monteagudo|Villa Clara|22.45672|-79.47369|0
Montenegro|Villa Clara|22.53228|-80.01729|0
Montería|Villa Clara|22.19572|-79.64465|0
Mora|Villa Clara|22.66957|-79.7033|0
Morales|Villa Clara|22.8|-80.28333|0
Morales|Villa Clara|22.8|-80.25|0
Morales|Villa Clara|22.8|-80.23333|0
Morales|Villa Clara|22.7|-79.85|0
Morales|Villa Clara|22.25|-79.4|0
Morales y Quintana|Villa Clara|22.83333|-80.3|0
Mordazo|Villa Clara|22.63853|-80.45065|0
Morejón|Villa Clara|22.78333|-80.3|0
Motembo|Villa Clara|22.9046|-80.68888|0
Motembo Viejo|Villa Clara|22.86151|-80.70192|0
Muelas Quietas|Villa Clara|22.47452|-79.67694|0
Mujica|Villa Clara|22.31511|-79.50223|0
Mujica|Villa Clara|22.5543|-79.63552|0
Mártires del Moncada|Villa Clara|22.58889|-79.9058|0
Máximo|Villa Clara|22.23002|-79.63451|0
Naranjito|Villa Clara|22.20894|-79.67884|0
Natalia|Villa Clara|22.68196|-79.90659|0
Navarro|Villa Clara|22.64797|-79.77083|0
Nazareno|Villa Clara|22.17799|-79.68248|0
Negrín|Villa Clara|22.32924|-79.40618|0
Nieto|Villa Clara|22.73933|-80.5234|0
Nombre de Dios|Villa Clara|22.47951|-80.15789|0
Noruega|Villa Clara|22.5|-80.0|0
Nuestra Señora del Carmen|Villa Clara|22.50376|-79.9059|0
Nueva|Villa Clara|22.75|-79.96667|0
Obispo|Villa Clara|22.18583|-79.83194|0
Ojo de Agua|Villa Clara|22.25604|-79.97187|0
Ojo de Agua|Villa Clara|22.88333|-80.61667|0
Ojo de Agua|Villa Clara|22.63119|-79.91021|0
Ojo de Agua|Villa Clara|22.40624|-79.6266|0
Ojo de Agua|Villa Clara|22.38333|-79.83333|0
Ojo de Agua|Villa Clara|22.25|-79.75|0
Ojo de Agua|Villa Clara|22.85693|-80.23097|0
Ojo de Agua|Villa Clara|22.16076|-79.5413|0
Olayita|Villa Clara|22.68333|-80.26667|0
Oliver|Villa Clara|22.34196|-79.72581|0
Olivo|Villa Clara|22.41667|-79.95|0
Orosimbo|Villa Clara|22.28776|-80.0443|0
Orovio|Villa Clara|22.46667|-79.68333|0
Osvaldo Herrera|Villa Clara|22.31783|-80.05318|0
Ovidio Rivero|Villa Clara|22.44979|-79.93329|0
Padrón|Villa Clara|22.8|-80.65|0
Pajarito|Villa Clara|22.62021|-80.39243|0
Palazón|Villa Clara|22.32467|-79.43081|0
Palenque|Villa Clara|22.4879|-79.61313|0
Palenque|Villa Clara|22.48791|-79.61342|0
Palma Sola|Villa Clara|22.63333|-79.95|0
Palma Sola|Villa Clara|22.97417|-80.71538|0
Palmarejo|Villa Clara|22.74707|-80.03115|0
Palmarito|Villa Clara|22.85|-80.11667|0
Palmarito|Villa Clara|22.56667|-79.73333|0
Palmarito|Villa Clara|22.51667|-79.7|0
Palmarito|Villa Clara|22.31273|-80.10856|0
Palmarito|Villa Clara|22.22304|-79.68497|0
Palmarito|Villa Clara|22.48217|-79.61315|0
Palmas Altas|Villa Clara|22.51667|-80.25|0
Palo Bonito|Villa Clara|22.63858|-80.36542|0
Palo Prieto|Villa Clara|22.73333|-80.4|0
Palo Prieto|Villa Clara|22.20784|-79.81999|0
Panameño|Villa Clara|22.40824|-79.58668|0
Panchito Gómez Toro|Villa Clara|22.78429|-80.27599|0
Pancho Pérez|Villa Clara|22.89355|-80.14835|0
Pando|Villa Clara|22.3|-79.43333|0
Panqué Manacas|Villa Clara|22.60614|-80.34908|0
Pararrayo|Villa Clara|22.4428|-80.01362|0
Paraíso|Villa Clara|22.58365|-80.0302|0
Paredes|Villa Clara|22.53247|-79.88254|0
Paredones|Villa Clara|22.1876|-79.98855|0
Parrado|Villa Clara|22.76018|-79.91173|0
Parroquia|Villa Clara|22.46485|-79.92954|0
Pasión|Villa Clara|22.56667|-80.15|0
Paso Cavado|Villa Clara|22.8|-80.31667|0
Paso Real|Villa Clara|22.5775|-79.81917|0
Pastora|Villa Clara|22.41667|-80.16667|0
Pavón|Villa Clara|22.60207|-79.77217|0
Paz|Villa Clara|22.91667|-80.4|0
Pedro Enríquez Cafetal|Villa Clara|22.26667|-79.46667|0
Pedro Méndez|Villa Clara|22.10996|-79.92339|0
Pedro Salas|Villa Clara|22.79923|-80.26967|0
Pedroso|Villa Clara|22.38561|-80.17684|0
Pelayo|Villa Clara|22.34619|-80.18398|0
Pepilla|Villa Clara|22.23333|-79.6|0
Pepilla|Villa Clara|22.67889|-80.21556|0
Peralejo|Villa Clara|22.15833|-80.00833|0
Perotty|Villa Clara|22.19592|-79.56254|0
Perucho Faqueredo|Villa Clara|22.67361|-79.87111|0
Pesquero|Villa Clara|22.40085|-79.71166|0
Pesquero|Villa Clara|22.40122|-79.70323|0
Picadora|Villa Clara|22.55025|-80.03016|0
Pico Blanco|Villa Clara|22.02118|-79.93072|0
Picuarto|Villa Clara|22.23333|-79.98333|0
Piedra|Villa Clara|22.5287|-79.74668|0
Piedra Rosa|Villa Clara|22.43333|-79.98333|0
Piedra de Amolar|Villa Clara|22.30255|-79.91267|0
Pineda|Villa Clara|22.8|-80.28333|0
Pirindingo|Villa Clara|22.2578|-79.4934|0
Pirindingo|Villa Clara|22.61233|-79.7614|0
Pita|Villa Clara|22.9|-80.41667|0
Piñón|Villa Clara|22.80855|-79.9095|0
Piñón Número Dos|Villa Clara|22.80944|-79.90917|0
Placetas|Villa Clara|22.31377|-79.65384|55408
Plan Hortícola|Villa Clara|22.59845|-80.23934|0
Plantada Dos|Villa Clara|22.55075|-80.3715|0
Plantada Uno|Villa Clara|22.59719|-80.36362|0
Plata|Villa Clara|22.30272|-79.76426|0
Platanical|Villa Clara|22.53149|-80.1596|0
Platanico|Villa Clara|22.07553|-79.77098|0
Playa Emilio Córdova|Villa Clara|22.76847|-79.74002|0
Playa Ganuza|Villa Clara|22.98667|-80.53222|0
Playa Juan Francisco|Villa Clara|22.72925|-79.63978|0
Playa Piñón|Villa Clara|22.84139|-79.90908|0
Playa Sierra Morena|Villa Clara|22.97553|-80.47409|0
Playa Uvero|Villa Clara|22.86442|-79.92878|0
Pompeyo|Villa Clara|22.58333|-79.66667|0
Porvenir|Villa Clara|22.9|-80.48333|0
Porvenir|Villa Clara|22.16667|-80.01667|0
Porvenir|Villa Clara|22.23034|-79.48842|0
Potrero Güinía|Villa Clara|22.0506|-79.83107|0
Prado|Villa Clara|22.96667|-80.55|0
Pretiles|Villa Clara|22.05494|-79.98383|0
Prieto|Villa Clara|22.83435|-80.20969|0
Primera Concepción|Villa Clara|22.55|-79.88333|0
Primero de Enero|Villa Clara|22.25535|-79.81114|0
Progreso|Villa Clara|22.5|-79.78333|0
Progreso|Villa Clara|22.25|-79.91667|0
Provincial|Villa Clara|22.24412|-79.91229|0
Prudencia|Villa Clara|22.435|-79.71361|0
Pueblo Nuevo|Villa Clara|22.50506|-79.82329|0
Pueblo Nuevo|Villa Clara|22.31721|-79.36075|0
Pueblo Viejo|Villa Clara|22.57306|-79.22194|0
Pueblo Viejo|Villa Clara|22.12905|-80.03604|0
Puente Clemente|Villa Clara|22.21388|-79.98766|0
Puerta Colorada|Villa Clara|22.06872|-79.89742|0
Puerta Roja|Villa Clara|22.42011|-80.04695|0
Puerto Escondido|Villa Clara|22.5633|-80.23128|0
Puerto Escondido|Villa Clara|22.48333|-79.58333|0
Puerto Escondido|Villa Clara|22.56466|-80.23351|0
Punta|Villa Clara|22.75|-80.53333|0
Punta Albelo|Villa Clara|22.70509|-80.47321|0
Punta Felipe|Villa Clara|22.75677|-80.53761|0
Punta Hipólito|Villa Clara|22.65|-80.53333|0
Purpuli|Villa Clara|22.45434|-79.74396|0
Pérez|Villa Clara|22.93333|-80.55|0
Pérez|Villa Clara|22.85|-80.23333|0
Pérez|Villa Clara|22.8|-80.28333|0
Pérez|Villa Clara|22.78333|-80.3|0
Quemado de Güines|Villa Clara|22.78849|-80.25275|12736
Quevedo|Villa Clara|22.32758|-79.42024|0
Quince y Medio|Villa Clara|22.35411|-80.01097|0
Quintana|Villa Clara|22.38333|-79.48333|0
Quintanilla|Villa Clara|22.4761|-79.98689|0
Quintín Banderas|Villa Clara|22.85709|-80.35603|0
Ramal Dos Marías|Villa Clara|22.68333|-79.68333|0
Ramal Pura y Moraima|Villa Clara|22.71667|-79.73333|0
Ramblazo|Villa Clara|22.78333|-80.16667|0
Ramona|Villa Clara|22.84848|-80.34372|0
Rancho Veloz|Villa Clara|22.88051|-80.39106|4549
Ranchuelito|Villa Clara|22.25849|-79.94723|0
Ranchuelo|Villa Clara|22.37266|-80.15046|43695
Rebacadero|Villa Clara|22.2752|-79.89351|0
Recompensa|Villa Clara|22.65|-80.46667|0
Refugio|Villa Clara|22.56061|-79.63732|0
Remate de Ariosa|Villa Clara|22.28587|-79.48408|0
Remedios|Villa Clara|22.49493|-79.54536|34108
Remedios|Villa Clara|22.96543|-80.486|0
Reparto Jose Marti|Villa Clara|22.41262|-80.00291|0
Reparto Militar|Villa Clara|22.98047|-80.60087|0
Reparto Moro|Villa Clara|22.41606|-79.94509|0
Represa|Villa Clara|22.83333|-80.33333|0
República|Villa Clara|22.7721|-80.38686|0
Resolución|Villa Clara|22.81667|-80.3|0
Resolución|Villa Clara|22.83333|-80.33333|0
Resulta|Villa Clara|22.8|-80.06667|0
Revolución|Villa Clara|22.44744|-79.92471|0
Reyes|Villa Clara|22.81667|-80.26667|0
Ricardo Mojica|Villa Clara|22.36667|-79.46667|0
Rincón|Villa Clara|22.56667|-79.73333|0
Rincón Naranjo|Villa Clara|22.02761|-79.9764|0
Rivera|Villa Clara|22.93333|-80.55|0
Roberto Rodríguez|Villa Clara|22.59503|-79.75551|0
Roberto Rodríguez|Villa Clara|22.28308|-79.66748|0
Rodrigo|Villa Clara|22.97523|-80.67433|0
Rodrigo|Villa Clara|22.68523|-80.18999|0
Rodríguez|Villa Clara|22.83333|-80.31667|0
Rodríguez|Villa Clara|22.59111|-80.27806|0
Rojas|Villa Clara|22.46989|-79.50407|0
Rojas|Villa Clara|22.36467|-80.05815|0
Rojas|Villa Clara|22.3433|-79.45983|0
Rojo|Villa Clara|22.67667|-80.16472|0
Romano|Villa Clara|22.5|-79.76667|0
Rosalía|Villa Clara|22.44557|-79.62902|0
Rosalía|Villa Clara|22.41905|-80.21443|0
Rosario|Villa Clara|22.53333|-79.58333|0
Rosario|Villa Clara|22.48333|-79.83333|0
Rosario|Villa Clara|22.36667|-79.71667|0
Rose|Villa Clara|22.54301|-80.26771|0
Ruico|Villa Clara|22.18333|-80.0|0
Ruiz|Villa Clara|22.81667|-80.26667|0
Ruiz|Villa Clara|22.8|-80.31667|0
Ruiz|Villa Clara|22.78333|-80.28333|0
Saavedra|Villa Clara|22.84003|-80.07432|0
Sabana|Villa Clara|22.32013|-79.91338|0
Sabana Oropesa|Villa Clara|22.48972|-79.91595|0
Sabanas de Pedro Barba|Villa Clara|22.25|-79.46667|0
Sabanilla|Villa Clara|22.9|-80.33333|0
Sabanilla|Villa Clara|22.19778|-79.50111|0
Sabanita|Villa Clara|22.04839|-79.9588|0
Sabicú|Villa Clara|22.83333|-80.21667|0
Sabino Hernández|Villa Clara|22.61948|-80.37525|0
Sabucedo|Villa Clara|22.65|-79.76667|0
Sagua la Chica|Villa Clara|22.68874|-79.69563|0
Sagua la Grande|Villa Clara|22.80599|-80.0742|62073
Salamanca|Villa Clara|22.42959|-79.67689|0
Salamanca|Villa Clara|22.42917|-79.67667|0
Salina|Villa Clara|22.63333|-79.15|0
Salvador|Villa Clara|22.73333|-80.13333|0
Salvadora|Villa Clara|22.74225|-80.39709|0
San Agustín|Villa Clara|22.66667|-79.95|0
San Agustín|Villa Clara|22.57778|-80.33889|0
San Agustín|Villa Clara|22.56667|-79.86667|0
San Agustín|Villa Clara|22.55|-79.86667|0
San Alberto|Villa Clara|22.4215|-79.59462|0
San Alejandro|Villa Clara|22.46667|-80.13333|0
San Amador|Villa Clara|22.55528|-80.46667|0
San Andrés|Villa Clara|22.7|-79.96667|0
San Andrés|Villa Clara|22.3671|-79.63026|0
San Andrés del Corojal|Villa Clara|22.41673|-79.85274|0
San Antonio|Villa Clara|22.62444|-79.95162|0
San Antonio|Villa Clara|22.56667|-80.0|0
San Antonio|Villa Clara|22.46667|-79.66667|0
San Antonio|Villa Clara|22.44108|-79.91477|0
San Antonio|Villa Clara|22.41667|-79.6|0
San Antonio|Villa Clara|22.65|-79.66667|0
San Antonio|Villa Clara|22.58904|-79.7774|0
San Antonio de Abajo|Villa Clara|22.16667|-79.58333|0
San Antonio de Sabanilla|Villa Clara|22.88333|-80.35|0
San Antonio de Veitía|Villa Clara|22.86667|-80.31667|0
San Antonio de las Vueltas|Villa Clara|22.51631|-79.70102|0
San Benigno|Villa Clara|22.42798|-79.66822|0
San Bernardo|Villa Clara|22.69112|-79.89783|0
San Cayetano|Villa Clara|22.37743|-79.46491|0
San Cristóbal|Villa Clara|22.24841|-79.57349|0
San Diego|Villa Clara|22.8794|-80.45832|0
San Diego del Valle|Villa Clara|22.54569|-80.09633|0
San Dionisio|Villa Clara|22.78333|-80.58333|0
San Enrique|Villa Clara|22.89848|-80.40143|0
San Federico|Villa Clara|22.3|-80.06667|0
San Felipe|Villa Clara|22.73333|-80.35|0
San Felipe|Villa Clara|22.28809|-79.57494|0
San Francisco|Villa Clara|22.96556|-80.485|0
San Francisco|Villa Clara|22.88333|-80.3|0
San Francisco|Villa Clara|22.86667|-80.38333|0
San Francisco|Villa Clara|22.83333|-80.21667|0
San Francisco|Villa Clara|22.6|-80.25|0
San Francisco|Villa Clara|22.5553|-79.90445|0
San Francisco|Villa Clara|22.53333|-79.71667|0
San Francisco|Villa Clara|22.48333|-79.73333|0
San Francisco|Villa Clara|22.35|-79.58333|0
San Francisco|Villa Clara|22.18333|-80.0|0
San Francisco|Villa Clara|22.85862|-80.72146|0
San Francisco|Villa Clara|22.18945|-79.52936|0
San Gregorio|Villa Clara|22.27832|-79.43224|0
San Jacinto|Villa Clara|22.62614|-80.23623|0
San Jerónimo|Villa Clara|22.81667|-80.63333|0
San Joaquín|Villa Clara|22.45|-79.95|0
San Joaquín|Villa Clara|22.29723|-80.02327|0
San Joaquín|Villa Clara|22.48604|-80.06926|0
San José|Villa Clara|22.90172|-80.40318|0
San José|Villa Clara|22.86667|-80.36667|0
San José|Villa Clara|22.8|-80.28333|0
San José|Villa Clara|22.69333|-80.06361|0
San José|Villa Clara|22.55|-79.96667|0
San José|Villa Clara|22.55|-79.78333|0
San José|Villa Clara|22.55|-79.68333|0
San José|Villa Clara|22.51667|-79.7|0
San José|Villa Clara|22.46667|-79.98333|0
San José|Villa Clara|22.45|-79.78333|0
San José|Villa Clara|22.16667|-80.11667|0
San José|Villa Clara|22.63331|-79.97771|0
San José|Villa Clara|22.60068|-80.07369|0
San José|Villa Clara|22.53211|-80.13369|0
San José|Villa Clara|22.85872|-80.62309|0
San José|Villa Clara|22.53255|-80.13313|0
San José|Villa Clara|22.17894|-79.52992|0
San José de Guacacoa|Villa Clara|22.24923|-80.06901|0
San Juan|Villa Clara|22.86667|-80.33333|0
San Juan|Villa Clara|22.8|-80.05|0
San Juan|Villa Clara|22.55|-79.78333|0
San Juan|Villa Clara|22.71667|-79.76667|0
San Juan|Villa Clara|22.64473|-80.20231|0
San Juan|Villa Clara|22.57258|-79.9696|0
San Juan de Amaro|Villa Clara|22.65261|-80.20076|0
San Juan de Dios|Villa Clara|22.43333|-80.2|0
San Juan de la Palma|Villa Clara|22.35|-79.73333|0
San Juan de los Yeras|Villa Clara|22.33272|-80.10627|0
San Lino|Villa Clara|22.37617|-79.57419|0
San Lorenzo|Villa Clara|22.46667|-80.0|0
San Lorenzo|Villa Clara|22.76142|-80.09259|0
San Lucas|Villa Clara|22.516|-79.93333|0
San Luis|Villa Clara|22.88333|-80.31667|0
San Luis|Villa Clara|22.91343|-80.44889|0
San Lázaro|Villa Clara|22.51667|-79.9|0
San Lázaro|Villa Clara|22.66667|-79.7|0
San Manuel|Villa Clara|22.34351|-79.52208|0
San Manuel|Villa Clara|22.45107|-79.67876|0
San Manuel|Villa Clara|22.6738|-80.09741|0
San Miguel|Villa Clara|22.51213|-79.90229|0
San Miguel|Villa Clara|22.43333|-80.06667|0
San Miguel|Villa Clara|22.4|-79.98333|0
San Miguel|Villa Clara|22.11667|-79.91667|0
San Miguel|Villa Clara|22.8|-80.28333|0
San Miguel y Las Marías|Villa Clara|22.53333|-79.88333|0
San Modesto|Villa Clara|22.24481|-79.57872|0
San Nicolás|Villa Clara|22.81667|-80.23333|0
San Pablo|Villa Clara|22.35|-79.6|0
San Pablo|Villa Clara|22.93821|-80.63731|0
San Pedro|Villa Clara|22.93333|-80.66667|0
San Pedro|Villa Clara|22.83333|-80.2|0
San Pedro|Villa Clara|22.71806|-80.00528|0
San Pedro|Villa Clara|22.89086|-80.5225|0
San Pedro|Villa Clara|22.15429|-79.54758|0
San Pedro|Villa Clara|22.5934|-80.2288|0
San Rafael|Villa Clara|22.92878|-80.43427|0
San Rafael|Villa Clara|22.9285|-80.43379|0
San Rafael|Villa Clara|22.59668|-80.11944|0
San Rafael|Villa Clara|22.58552|-79.86096|0
San Rafael|Villa Clara|22.46667|-80.11667|0
San Rafael|Villa Clara|22.45|-79.98333|0
San Rafael|Villa Clara|22.38333|-79.58333|0
San Rafael|Villa Clara|22.40472|-80.07612|0
San Ramón|Villa Clara|22.96667|-80.55|0
San Ramón|Villa Clara|22.46667|-79.98333|0
San Ramón|Villa Clara|22.46667|-79.95|0
San Ramón|Villa Clara|22.4|-80.15|0
San Ramón|Villa Clara|22.38333|-80.18333|0
San Ramón|Villa Clara|22.35524|-79.63764|0
San Ramón|Villa Clara|22.86765|-80.24471|0
San Salvador|Villa Clara|22.51667|-79.9|0
San Sebastián|Villa Clara|22.63333|-79.96667|0
San Sebastián|Villa Clara|22.4|-80.16667|0
San Severino|Villa Clara|22.2572|-79.69288|0
San Valentín|Villa Clara|22.74755|-80.25892|0
San Vicente|Villa Clara|22.94456|-80.47105|0
San Vicente|Villa Clara|22.35|-79.73333|0
San Vicente|Villa Clara|22.92167|-80.47444|0
Santa Amalia|Villa Clara|22.55|-79.6|0
Santa Amalia|Villa Clara|22.50478|-80.15614|0
Santa Ana|Villa Clara|22.85|-80.06667|0
Santa Ana|Villa Clara|22.81667|-80.3|0
Santa Ana|Villa Clara|22.63333|-79.88333|0
Santa Ana|Villa Clara|22.58333|-79.83333|0
Santa Ana|Villa Clara|22.41376|-79.67187|0
Santa Ana|Villa Clara|22.22989|-79.568|0
Santa Bárbara|Villa Clara|22.43333|-79.88333|0
Santa Bárbara|Villa Clara|22.46362|-79.91792|0
Santa Catalina|Villa Clara|22.38333|-80.23333|0
Santa Clara|Villa Clara|22.86667|-80.38333|0
Santa Clara|Villa Clara|22.16667|-79.76667|0
Santa Clara|Villa Clara|22.40711|-79.96581|250512
Santa Clarita|Villa Clara|22.3675|-79.71355|0
Santa Clarita|Villa Clara|22.65497|-79.89689|0
Santa Coloma|Villa Clara|22.79742|-80.21289|0
Santa Elena|Villa Clara|22.38333|-79.8|0
Santa Elena|Villa Clara|22.65241|-80.24568|0
Santa Eulogia|Villa Clara|22.38333|-79.95|0
Santa Irene|Villa Clara|22.42866|-80.20013|0
Santa Isabel|Villa Clara|22.46667|-79.75|0
Santa Isabel|Villa Clara|22.72917|-80.27417|0
Santa Isabel de Itabo|Villa Clara|22.75|-80.28333|0
Santa Justa|Villa Clara|22.5735|-80.12583|0
Santa Lucía|Villa Clara|22.98333|-80.58333|0
Santa Lutgarda|Villa Clara|22.38333|-79.8|0
Santa Lutgarda|Villa Clara|22.34666|-79.94133|0
Santa Lutgarda|Villa Clara|22.94722|-80.53583|0
Santa María|Villa Clara|22.61667|-80.28333|0
Santa María|Villa Clara|22.38333|-80.2|0
Santa María|Villa Clara|22.70184|-80.04695|0
Santa Rita|Villa Clara|22.43333|-79.63333|0
Santa Rosa|Villa Clara|22.68333|-80.36667|0
Santa Rosa|Villa Clara|22.51667|-79.66667|0
Santa Rosa|Villa Clara|22.48333|-79.7|0
Santa Rosa|Villa Clara|22.00976|-79.81126|0
Santa Rosa|Villa Clara|22.38333|-80.11667|0
Santa Rosa|Villa Clara|22.49409|-79.56986|0
Santa Sofía|Villa Clara|22.86818|-80.37613|0
Santa Teresa|Villa Clara|22.81667|-80.28333|0
Santa Teresa|Villa Clara|22.58333|-79.71667|0
Santa Teresa|Villa Clara|22.75|-80.08333|0
Santana|Villa Clara|22.43333|-79.81667|0
Santana|Villa Clara|22.4|-79.78333|0
Santiaguillo|Villa Clara|22.83333|-80.3|0
Santo Domingo|Villa Clara|22.5867|-80.24259|45476
Santo Tomás|Villa Clara|22.70893|-80.06992|0
Santo Tomás|Villa Clara|22.69472|-80.05944|0
Sariego|Villa Clara|22.58333|-80.35|0
Secadero|Villa Clara|22.83174|-80.63932|0
Segunda Concepción|Villa Clara|22.56667|-79.88333|0
Segurola|Villa Clara|22.7|-79.98333|0
Seibabo|Villa Clara|22.29068|-79.97705|0
Sema foro|Villa Clara|22.33333|-80.1|0
Serrana|Villa Clara|22.15|-80.06667|0
Sevilla|Villa Clara|22.77449|-80.25429|0
Shangai|Villa Clara|22.21068|-79.73359|0
Sierra Morena|Villa Clara|22.95158|-80.51532|0
Sierrezuela|Villa Clara|22.59806|-79.81289|0
Siete Pasos|Villa Clara|22.65|-79.73333|0
Siguanea|Villa Clara|22.82486|-80.66151|0
Siguanea|Villa Clara|22.82464|-80.66164|0
Silencio|Villa Clara|22.63333|-79.96667|0
Silencio|Villa Clara|22.55|-79.71667|0
Simón Bolívar|Villa Clara|22.14087|-80.00164|0
Sin Nombre|Villa Clara|22.56626|-80.05665|0
Sinaloa|Villa Clara|22.58333|-79.76667|0
Sitiecito|Villa Clara|22.74382|-80.08513|0
Sitio Grande|Villa Clara|22.69293|-80.06352|0
Sitio Viandas|Villa Clara|22.56034|-80.40447|0
Sitio Yera|Villa Clara|22.06993|-80.02678|0
Sociedad|Villa Clara|22.68125|-80.26095|0
Socorro|Villa Clara|22.91667|-80.58333|0
Soler|Villa Clara|22.37795|-80.07277|0
Solís|Villa Clara|22.83333|-80.4|0
Solís|Villa Clara|22.83333|-80.38333|0
Sosa|Villa Clara|22.78333|-79.91667|0
Suazo|Villa Clara|22.26666|-79.82259|0
Sucesión de Ruiz|Villa Clara|22.78333|-80.28333|0
Sucesores de Fernández|Villa Clara|22.3|-79.51667|0
Sucesores de Rojas|Villa Clara|22.35|-79.5|0
Surí Primera|Villa Clara|22.76657|-80.34155|0
Sánchez|Villa Clara|22.8|-80.3|0
Taguayabón|Villa Clara|22.4777|-79.65075|0
Tahón|Villa Clara|22.34206|-79.579|0
Tajadora|Villa Clara|22.62453|-80.06131|0
Tajadora|Villa Clara|22.67232|-79.89879|0
Tamarindo|Villa Clara|22.47431|-80.21894|0
Tanteo|Villa Clara|22.66667|-79.75|0
Tanteras|Villa Clara|22.25649|-79.63331|0
Tarafa|Villa Clara|22.46656|-79.75439|0
Tartesio|Villa Clara|22.9|-80.43333|0
Tasajera|Villa Clara|22.34833|-79.4156|0
Terrenos del Central Adela|Villa Clara|22.26667|-79.43333|0
Texico|Villa Clara|22.51149|-79.51675|0
Tibisial|Villa Clara|22.22624|-79.5223|0
Tierra Fría|Villa Clara|22.71334|-79.66159|0
Tierra Hueca|Villa Clara|22.8773|-80.27201|0
Toledo|Villa Clara|22.92694|-80.46778|0
Topes de Collantes, El Chorrito|Villa Clara|21.90796|-80.00826|0
Toranzo|Villa Clara|22.47213|-79.59242|0
Trancas|Villa Clara|22.44223|-80.21879|0
Tres Carolinas|Villa Clara|22.5856|-80.22646|0
Tres Palacios|Villa Clara|22.7|-80.5|0
Tres Pasos|Villa Clara|22.0565|-79.80846|0
Triana|Villa Clara|22.76667|-80.25|0
Triana|Villa Clara|22.15661|-80.00527|0
Triunfo de la Revolución|Villa Clara|22.72402|-79.99299|0
Triunvirato|Villa Clara|22.63386|-79.86639|0
Triángulo|Villa Clara|22.70315|-80.46538|0
Tropezón|Villa Clara|22.9|-80.6|0
Tuinicú|Villa Clara|22.58061|-79.84862|0
Tulipán|Villa Clara|22.46509|-79.54849|0
Tumba la Burra|Villa Clara|22.43756|-80.07237|0
Ugarte|Villa Clara|22.45|-79.98333|0
Unidad Proletaria|Villa Clara|22.68835|-80.01216|0
Unidad Victoria|Villa Clara|22.6839|-80.00474|0
Unión de Mesa|Villa Clara|22.74066|-80.07892|0
Urrutia|Villa Clara|22.31739|-79.53208|0
Valdespino|Villa Clara|22.17531|-79.58648|0
Valdesuso|Villa Clara|22.27245|-79.37788|0
Vega Alta|Villa Clara|22.54978|-79.81898|1061
Vega Redonda|Villa Clara|22.6167|-79.75|0
Vega de Palma|Villa Clara|22.49166|-79.69402|0
Vega del Hoyo|Villa Clara|22.58333|-79.8|0
Vegas|Villa Clara|22.16667|-79.93333|0
Vegas Nuevas|Villa Clara|22.31654|-79.98956|0
Vegetales|Villa Clara|22.88039|-80.05864|0
Veguita|Villa Clara|22.36583|-80.05056|0
Veguitas|Villa Clara|22.03381|-79.99463|0
Veinte de Mayo|Villa Clara|22.35587|-79.75044|0
Veintiséis de Julio|Villa Clara|22.56239|-80.21142|0
Vergel|Villa Clara|22.43811|-79.4471|0
Vesubio|Villa Clara|22.85388|-80.66014|0
Viamones|Villa Clara|22.65823|-80.2964|0
Viana|Villa Clara|22.73317|-79.99427|0
Vicentica|Villa Clara|22.41814|-80.00962|0
Victoria|Villa Clara|22.16667|-80.0|0
Victoria|Villa Clara|22.59848|-80.03908|0
Victoria|Villa Clara|22.31583|-79.74634|0
Victoria|Villa Clara|22.60221|-80.01347|0
Villa Elena|Villa Clara|22.28266|-79.68554|0
Villa Fe|Villa Clara|22.43333|-79.95|0
Villa Onelia|Villa Clara|22.46558|-79.54889|0
Villa Verde|Villa Clara|22.91667|-80.38333|0
Villa Zoraida|Villa Clara|22.41667|-80.03333|0
Villavicencio|Villa Clara|22.76667|-80.23333|0
Virgen de Regla|Villa Clara|22.35|-79.78333|0
Virginia|Villa Clara|22.39106|-80.16541|0
Vista Alegre|Villa Clara|22.86667|-80.36667|0
Vista Alegre|Villa Clara|22.55|-79.71667|0
Vista Alegre|Villa Clara|22.35474|-79.6742|0
Vista Hermosa|Villa Clara|22.9|-80.58333|0
Vista Hermosa|Villa Clara|23.00552|-80.59537|0
Vista Hermosa|Villa Clara|22.61809|-79.75769|0
Vista Hermosa|Villa Clara|22.48289|-79.83201|0
Vista Hermosa|Villa Clara|22.35225|-80.13626|0
Viñas|Villa Clara|22.42934|-79.52653|0
Viñas|Villa Clara|22.4288|-79.52634|0
Vásquez|Villa Clara|22.9|-80.6|0
Waldo Díaz|Villa Clara|22.84444|-80.5|0
Wilfredo Pagés|Villa Clara|22.55572|-80.03528|0
Yabucito|Villa Clara|22.58361|-80.15111|0
Yabú|Villa Clara|22.59321|-80.12403|0
Yagüey|Villa Clara|22.41715|-79.41414|0
Yániz|Villa Clara|22.83333|-79.98333|0
Zambumbia|Villa Clara|22.83333|-80.3|0
Zapatero|Villa Clara|22.25739|-80.03356|0
Zaza|Villa Clara|22.28333|-79.63333|0
Zona 1 de Vega Alta|Villa Clara|22.5499|-79.81973|0
Zona 2 de Vega Alta|Villa Clara|22.55001|-79.81789|0
Zulueta|Villa Clara|22.36744|-79.56881|0
Zulueta del Sur|Villa Clara|22.35|-79.58333|0
Álvarez|Villa Clara|22.71169|-80.49246|0
Álvarez|Villa Clara|22.61667|-80.2|0
Ángel Bombino|Villa Clara|22.04065|-79.85342|0""",
    )
}
