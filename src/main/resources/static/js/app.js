"use strict";

document.querySelectorAll("form[data-confirm]").forEach((form) => {
  form.addEventListener("submit", (event) => {
    if (!window.confirm(form.dataset.confirm)) event.preventDefault();
  });
});

document.querySelectorAll("textarea[data-count]").forEach((field) => {
  const count = document.getElementById(field.dataset.count);
  if (!count) return;
  const update = () => { count.textContent = String(field.value.length); };
  field.addEventListener("input", update);
  update();
});

const educationLevel = document.getElementById("educationLevel");
const offer = document.getElementById("offerId");
if (educationLevel && offer) {
  const filterOffers = () => {
    const selectedLevel = educationLevel.value;
    Array.from(offer.options).forEach((option) => {
      if (!option.dataset.level) return;
      option.hidden = Boolean(selectedLevel) && option.dataset.level !== selectedLevel;
    });
    const selected = offer.options[offer.selectedIndex];
    if (selected && selected.dataset.level && selected.dataset.level !== selectedLevel) {
      offer.value = "";
    }
  };
  educationLevel.addEventListener("change", filterOffers);
  filterOffers();
}
