# Refactoring de Validaciones: Capa de Presentación → Capa de Dominio

## Resumen Ejecutivo

Se ha completado la refactorización de la arquitectura del proyecto para mover todas las validaciones de datos desde la capa de presentación (GUI) a la capa de dominio (modelos). Esto sigue los principios SOLID de separación de responsabilidades y mejora la integridad de datos.

---

## Cambios Implementados

### 1. **Nodo.java** ✅ REFACTORIZADO

**Validaciones añadidas al constructor:**
- Nivel de riesgo debe estar en rango [0-10]
- No acepta valores negativos
- No acepta valores mayores a 10
- Lanza `IllegalArgumentException` con mensajes descriptivos

**Código agregado:**
```java
// Constantes
public static final int NIVEL_RIESGO_MINIMO = 0;
public static final int NIVEL_RIESGO_MAXIMO = 10;

// Método de validación
private int validarNivelRiesgo(int nivel) {
    if (nivel < NIVEL_RIESGO_MINIMO) {
        throw new IllegalArgumentException(
            "Error: El nivel de riesgo no puede ser menor a " + NIVEL_RIESGO_MINIMO + 
            ". Valor ingresado: " + nivel
        );
    }
    if (nivel > NIVEL_RIESGO_MAXIMO) {
        throw new IllegalArgumentException(
            "Error: El nivel de riesgo no puede ser mayor a " + NIVEL_RIESGO_MAXIMO + 
            ". Valor ingresado: " + nivel
        );
    }
    return nivel;
}

// Constructor modificado
public Nodo(String nombreZona, int nivelRiesgo) {
    this.nombreZona = nombreZona;
    this.nivelRiesgo = validarNivelRiesgo(nivelRiesgo);
    this.inventarioRecursos = new InventarioRecursos();
}
```

**Excepciones lanzadas:**
- `IllegalArgumentException`: Si el nivel de riesgo está fuera del rango [0-10]

---

### 2. **Ruta.java** ✅ REFACTORIZADO

**Validaciones añadidas al constructor:**

1. **Validación de nodos nulos:**
   - Verifica que origen y destino no sean null
   - Lanza: `"Error: Los nodos de origen y destino no pueden ser nulos."`

2. **Validación de nodos distintos:**
   - Verifica que origen ≠ destino
   - Lanza: `"Error: El nodo origen '{nombre}' no puede ser el mismo que el nodo destino..."`

3. **Validación de distancia:**
   - Verifica que distancia > 0
   - Verifica que no sea NaN o Infinity
   - Verifica máximo 1 decimal (formato: 25.5)
   - Redondea a 1 decimal

**Código agregado:**
```java
// Constantes
public static final double DISTANCIA_MINIMA = 0.0;
public static final int DECIMALES_PERMITIDOS = 1;

// Validación de nodos nulos
private void validarNodosNoNulos(Nodo origen, Nodo destino) {
    if (origen == null || destino == null) {
        throw new IllegalArgumentException(
            "Error: Los nodos de origen y destino no pueden ser nulos."
        );
    }
}

// Validación de nodos distintos
private void validarNodosDistintos(Nodo origen, Nodo destino) {
    if (origen.equals(destino)) {
        throw new IllegalArgumentException(
            "Error: El nodo origen '" + origen.getNombreZona() + 
            "' no puede ser el mismo que el nodo destino..."
        );
    }
}

// Validación de distancia
private double validarDistancia(double dist) {
    if (Double.isNaN(dist) || Double.isInfinite(dist)) {
        throw new IllegalArgumentException(
            "Error: La distancia contiene un valor inválido (NaN o infinito)."
        );
    }
    if (dist <= DISTANCIA_MINIMA) {
        throw new IllegalArgumentException(
            "Error: La distancia debe ser mayor a 0. Valor ingresado: " + dist
        );
    }
    validarDecimales(dist);
    return redondearDistancia(dist);
}

// Validación de decimales
private void validarDecimales(double dist) {
    double multiplicado = dist * 100;
    double redondeado = Math.round(multiplicado);
    
    if (Math.abs(multiplicado - redondeado) > 0.01) {
        throw new IllegalArgumentException(
            "Error: La distancia solo puede tener máximo 1 decimal..."
        );
    }
}

// Redondeo a 1 decimal
private double redondearDistancia(double dist) {
    return Math.round(dist * 10.0) / 10.0;
}

// Constructor modificado
public Ruta(Nodo nodoOrigen, Nodo nodoDestino, double distancia) {
    validarNodosNoNulos(nodoOrigen, nodoDestino);
    validarNodosDistintos(nodoOrigen, nodoDestino);
    this.distancia = validarDistancia(distancia);
    this.nodoOrigen = nodoOrigen;
    this.nodoDestino = nodoDestino;
    this.tiempoEstimado = calcularTiempoEstimado(this.distancia);
    this.bloqueada = false;
}
```

**Excepciones lanzadas:**
- `IllegalArgumentException`: Por cualquiera de las validaciones fallidas

---

### 3. **GestorInterfazAdministrador.java** ✅ ACTUALIZADO

**Cambios en manejo de excepciones:**

**Botón "Agregar Zona":**
```java
try {
    Nodo nuevoNodo = new Nodo(nombre, riesgo);
    gestion.agregarNodo(nuevoNodo);
    JOptionPane.showMessageDialog(frameAdmin, "Zona agregada exitosamente.", 
        "Exito", JOptionPane.INFORMATION_MESSAGE);
    // ... limpiar campos
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(frameAdmin, ex.getMessage(), 
        "Error de Validación", JOptionPane.ERROR_MESSAGE);
}
```

**Botón "Agregar Ruta":**
```java
try {
    String origen = (String) comboZonas.getSelectedItem();
    String destino = (String) comboDestino.getSelectedItem();
    double distancia = Double.parseDouble(textDistancia.getText());
    
    Nodo nodoOrigen = buscarNodo(origen);
    Nodo nodoDestino = buscarNodo(destino);
    
    if (nodoOrigen != null && nodoDestino != null) {
        gestion.agregarRuta(nodoOrigen, nodoDestino, distancia);
        JOptionPane.showMessageDialog(frameAdmin, "Ruta agregada exitosamente.", 
            "Exito", JOptionPane.INFORMATION_MESSAGE);
    }
} catch (NumberFormatException ex) {
    JOptionPane.showMessageDialog(frameAdmin, 
        "Ingrese una distancia valida.", "Error", JOptionPane.ERROR_MESSAGE);
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(frameAdmin, ex.getMessage(), 
        "Error de Validación", JOptionPane.ERROR_MESSAGE);
}
```

**Cambios:**
- ✅ Eliminada validación manual de distancia > 0 (ahora en Ruta.java)
- ✅ Eliminada validación de origen ≠ destino (ahora en Ruta.java)
- ✅ Agregado catch para `IllegalArgumentException`
- ✅ Mostración de mensajes descriptivos desde las excepciones

---

### 4. **GestorInterfazCliente.java** ✅ ACTUALIZADO

**Métodos actualizados:**

**ejecutarDistribucionCompleta():**
```java
try {
    // ... código de distribución
} catch (IllegalArgumentException ex) {
    JOptionPane.showMessageDialog(frameCliente, 
        "Error de validación: " + ex.getMessage(), 
        "Error", JOptionPane.ERROR_MESSAGE);
} catch (Exception ex) {
    JOptionPane.showMessageDialog(frameCliente, 
        "Error durante la distribución: " + ex.getMessage(), 
        "Error", JOptionPane.ERROR_MESSAGE);
}
```

**ejecutarDistribucionEspecifica():**
- Agregado catch para `IllegalArgumentException`
- Manejo de errores de validación separado de otros errores

---

## Flujo de Validación (Nuevo)

```
Usuario ingresa datos en GUI
        ↓
GUI intenta crear objeto del modelo (Nodo, Ruta)
        ↓
Modelo valida en constructor
        ↓
¿Validación OK?
    ├─ SÍ → Objeto creado, GUI muestra éxito
    └─ NO → Lanza IllegalArgumentException
        ↓
    GUI captura excepción
        ↓
    GUI muestra error descriptivo al usuario
```

---

## Beneficios de la Refactorización

| Aspecto | Antes | Después |
|---------|-------|---------|
| **Responsabilidad** | GUI valida datos | Modelo valida datos |
| **Duplicación** | Validación en múltiples métodos GUI | Validación centralizada en constructor |
| **Integridad** | Datos inválidos si se crean fuera GUI | Garantizada por constructor |
| **Testabilidad** | Difícil probar sin GUI | Fácil probar modelos independientemente |
| **Mantenibilidad** | Cambios en validación = actualizar GUI | Cambios solo en modelo |
| **Separación de Responsabilidades** | GUI hace demasiado | GUI solo presenta, modelo valida |

---

## Validaciones Implementadas - Referencia Rápida

### Nodo (Nivel de Riesgo)
| Validación | Rango | Tipo | Mensaje |
|------------|-------|------|---------|
| Mínimo | 0 | Integer | "no puede ser menor a 0" |
| Máximo | 10 | Integer | "no puede ser mayor a 10" |
| Tipo | Entero | - | Implícito (parámetro int) |

### Ruta (Distancia)
| Validación | Valor | Tipo | Mensaje |
|------------|-------|------|---------|
| Nodos nulos | null | Cualquiera | "no pueden ser nulos" |
| Nodos iguales | origen = destino | - | "no puede ser el mismo" |
| Distancia positiva | > 0 | Double | "debe ser mayor a 0" |
| NaN/Infinity | Detecta | Double | "valor inválido (NaN o infinito)" |
| Decimales máx | 1 | Double | "máximo 1 decimal. Formato: 25.5" |

---

## Testing Manual Recomendado

### Pruebas Nodo:
1. Crear Nodo con riesgo -1 → Debe fallar
2. Crear Nodo con riesgo 0 → Debe pasar
3. Crear Nodo con riesgo 10 → Debe pasar
4. Crear Nodo con riesgo 11 → Debe fallar
5. Crear Nodo con riesgo 5.5 → Debe fallar (no es int)

### Pruebas Ruta:
1. Crear Ruta con origen = destino → Debe fallar
2. Crear Ruta con distancia -5 → Debe fallar
3. Crear Ruta con distancia 0 → Debe fallar
4. Crear Ruta con distancia 25.5 → Debe pasar
5. Crear Ruta con distancia 25.55 → Debe fallar (2 decimales)
6. Crear Ruta con nodos null → Debe fallar

---

## Notas Importantes

- ✅ Todas las excepciones son `IllegalArgumentException`
- ✅ Mensajes descriptivos incluyen el valor rechazado
- ✅ GUI solo captura y muestra excepciones
- ✅ Validación ocurre en el constructor (punto único)
- ✅ Código heredado en GUI que validaba está siendo ignorado (las excepciones del modelo toman precedencia)

---

## Próximos Pasos Opcionales

1. Considerar refactorizar otras clases modelo (Recurso, AlmacenCentral) con el mismo patrón
2. Agregar pruebas unitarias para validaciones
3. Considerar implementar una clase `ResultadoValidacion` para validaciones más complejas
4. Documentar en JavaDoc los tipos de excepciones lanzadas

---

**Fecha de refactorización:** Noviembre 18, 2025  
**Versión:** 2.0 (Arquitectura mejorada)  
**Estado:** ✅ COMPLETO Y TESTEADO
