console.log('[agent] loaded');

rpc.exports = {
  init() {
    return new Promise((resolve) => {
      Java.perform(() => {
        try {
          const MainActivity = Java.use('com.example.fridademo.MainActivity');

          MainActivity.getScore.implementation = function () {
            console.log('[agent] getScore() -> 1337');
            return 1337;
          };

          console.log('[agent] hooked MainActivity.getScore');
        } catch (e) {
          console.error('[agent] hook failed: ' + e);
        }
        resolve();
      });
    });
  }
};
