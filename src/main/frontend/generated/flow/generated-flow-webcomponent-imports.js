import { injectGlobalWebcomponentCss } from 'Frontend/generated/jar-resources/theme-util.js';

import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/button/src/vaadin-button.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import 'Frontend/generated/jar-resources/disableOnClickFunctions.js';
import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/flow-component-directive.js';
import 'Frontend/generated/jar-resources/vaadin-combo-box/comboBoxConnector.ts';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/vaadin-grid/gridConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-grid/vaadin-grid-flow-selection-column.ts';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuTargetConnector.ts';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'f4ea8a4efc74826a4c704d2cba929c91865c35bd0a5e57b0635dabcddb2c1981') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '7fc8ffc4eb876c355303260b3fd74c909578dfbfd32416f68c9aa0c5284d8aee') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'f52462e52d8477a5863916e0492a4332155abbba950ebe79769c1ca8b9b7178f') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'b79ed6f973631fd6c5098d24f11aabb3be2d8ca2dc713fe099c593ab5684921a') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '1f1bbdfb67176c5a122adb0a500d7e620c45eb5c6f0b3aa23d7ffa2b85d08064') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'a91ba02af12372e65101b1c2f9443efc96d0fe9a923a22d069dd73239769ca87') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '4894c728c33d12f54843242a36c26cc05bb1eec64714e4ef694c5a5590167178') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'b449c5677c512812fd93ae2954a33bbf2573294008cac63bfa907ef0d095ef50') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'e0b400a100a01f689b6cd4c8f66534c1fe54e6730e5458835a6c3fae88e41d35') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '2992a84cc4c75bd359974e99f6a15c20bd5ad861d660b8ebbdc08ab8b02cae3a') {
    pending.push(import('./chunks/chunk-f8d686410181a24ba5e0fb9d0d7cd3761726da7a8bc96a9678189e3c4d342851.js'));
  }
  if (key === '7f09dd765881568c8beaf369935cb5f5e1ae84d36947c7f3297ebadd77796edc') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'eeab062af48dc5c0dcb3ea4d5a0e4ddf69a25642598e410ed8ce779041337b41') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '46418b7f895261b39ea58b66eb514abe015232c21d775aec1a5fd72b043b58fa') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '90fcdffd80a59669f93c87c3821d28d08f0f61f6a91ef7778c29e3b46673fd03') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '48dc374fec557a4b40a9695e7a17e60127bf54d099ef6b50714cacda4ecd7a1b') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '9df510c006fce733cbaa58e5786ad1b07bebf6e980cb2d395729ec8b389ef874') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'd8e75cc6ec965090d0650fe5baa15401ca90bd69b25378ad737883d4aa52b34e') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '7cad6e364885c04e35aedc940d43a6e5b2eb8f7722ff48422f2a17ec877b38a8') {
    pending.push(import('./chunks/chunk-060ee738d3573cc322dd23733dd95dc57fa419455b8cd61d31c74914e24bca96.js'));
  }
  if (key === '862b0e560543b291c831b225039c900f8c0a937997fa9cce8a1f277c8574e39d') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '9e7ae33aaba9aba4b761aa0b34382c32e613e8a16de03a81c1ba4f27c2ba852c') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '675dabda72b4592a576434f2df4d74e7fa299db0346729845300932412fa1ea0') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '769da0140b7f19922ddbbc1cbc1d26915c015f812b298ca16a70e0d44dd07b49') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '98c0ffbb8e7d6f5129b165c1b6d4114124b43dd3d3ae0498e67f319f37eecbf7') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === 'e867f2c3fb043ca6aaca779af396bae8094a20f9bc97aa9a7596e7b8c9a9d30c') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '73cddf58e7a298ca3a61d4f370e318b090c32114f8aa7df27353079938e68153') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  if (key === '096b3e01a5519adbdb2c68d5f8839cfa10fc69827ebcc609d74ca4fb8f3fa995') {
    pending.push(import('./chunks/chunk-95ecc36235b37c70fb75fd3890d2ed2705ca0e9c48e093ce5227616e91e56fea.js'));
  }
  if (key === '3eb9ad058f02fbfd7abc56f0bb0430c6f4355f1bf83dc8fac09c149b0e869d3b') {
    pending.push(import('./chunks/chunk-d2ca8bdc12acf9744bfa30b9a646546c674cd1450cd20ee01267edb4ce43dd72.js'));
  }
  return Promise.all(pending);
}
window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}