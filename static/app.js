// Ask before destructive actions.
document.querySelectorAll('form[data-confirm]').forEach(function (form) {
  form.addEventListener('submit', function (event) {
    if (!window.confirm(form.dataset.confirm)) event.preventDefault();
  });
});
// Live filter for the department and register cards.
var filter = document.getElementById('filter');
if (filter) {
  filter.addEventListener('input', function () {
    var wanted = filter.value.toLowerCase();
    document.querySelectorAll('[data-name]').forEach(function (card) {
      card.hidden = card.dataset.name.toLowerCase().indexOf(wanted) === -1;
    });
  });
}
