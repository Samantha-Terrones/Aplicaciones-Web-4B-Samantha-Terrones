const DESCUENTOS = {
  "tecnologia": 15,
  "electronica": 15,
  "ropa": 30,
  "juguetes": 25,
  "alimentos": 10
};

app.get("/api/descuento", (req, res) => {
  const precio = parseFloat(req.query.precio);
  const categoria = req.query.categoria || "";

  if (isNaN(precio)) {
    return res.status(400).json({ message: "El precio es requerido y debe ser numerico" });
  }

  if (!categoria || categoria.trim() === "") {
    return res.status(400).json({ message: "La categoria es requerida" });
  }

  const categoriaNormalizada = categoria
      .trim()
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "");

  // Si la categoria esta en la lista usa su porcentaje; si es nueva, aplica 10% por defecto
  const porcentaje = DESCUENTOS[categoriaNormalizada] !== undefined
      ? DESCUENTOS[categoriaNormalizada]
      : 10;

  const precioFinal = Math.round(precio * (1 - porcentaje / 100) * 100) / 100;

  res.json({
    precio: precio,
    categoria: categoria.trim(),
    porcentaje: porcentaje,
    precioFinal: precioFinal
  });
});