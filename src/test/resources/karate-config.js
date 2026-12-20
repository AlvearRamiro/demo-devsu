function fn() {
  var digits = function (length) {
    var text = '';
    for (var i = 0; i < length; i++) {
      text += Math.floor(Math.random() * 10);
    }
    return text;
  };
  return {
    baseUrl: karate.properties['baseUrl'] || 'http://localhost:8080',
    today: karate.properties['today'],
    digits: digits
  };
}
