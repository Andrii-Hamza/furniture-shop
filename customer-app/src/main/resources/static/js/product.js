// Product card: shows the name of the selected colour next to "Колір:".
// The radio inputs come from templates/catalogue/products/product.html.
document.querySelectorAll('.swatch__input').forEach(input =>
    input.addEventListener('change', () => {
        document.getElementById('selected-color-name').textContent = input.dataset.colorName;
    }));
