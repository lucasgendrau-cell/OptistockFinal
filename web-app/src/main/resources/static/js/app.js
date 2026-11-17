/*
 * OptiStock - comportements progressifs (la page reste utilisable sans JS).
 * 1. Confirmation avant toute action destructive : <form data-confirm="...">
 * 2. Champ "fournisseur lie" visible uniquement pour le role FOURNISSEUR.
 * Pas de JavaScript inline dans les templates (compatible avec une future
 * Content-Security-Policy stricte).
 */
document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
      if (!window.confirm(form.getAttribute('data-confirm'))) {
        event.preventDefault();
      }
    });
  });

  document.querySelectorAll('[data-role-select]').forEach(function (select) {
    var target = document.getElementById(select.getAttribute('data-role-select'));
    if (!target) { return; }
    var input = target.querySelector('select, input');
    var refresh = function () {
      var isSupplier = select.value === 'FOURNISSEUR';
      target.hidden = !isSupplier;
      if (input) { input.required = isSupplier; }
    };
    select.addEventListener('change', refresh);
    refresh();
  });
});
