const $ = id => document.getElementById(id);
const addMessage = (text, who='ai') => {
  const el=document.createElement('div'); el.className='bubble '+who; el.textContent=text;
  $('messages').appendChild(el); $('messages').scrollTop=$('messages').scrollHeight;
};
window.addMessage = addMessage;
window.onVoiceStatus = text => $('status').textContent=text;
window.onNativeSpeech = text => {
  $('status').textContent='শুনেছি: '+text;
  $('prompt').value=text;
  handleText(text);
};
function startVoice(){
  if(window.Android) Android.startListening();
  else $('status').textContent='এই ফিচার Android অ্যাপে কাজ করবে';
}
function runCommand(command){
  if(window.Android) Android.openApp(command);
  else addMessage('এই কমান্ড Android অ্যাপে কাজ করবে');
}
function showBattery(){
  if(window.Android) addMessage('Battery: '+Android.getBattery());
}
function saveKey(){
  const key=$('apiKey').value.trim();
  if(!key){addMessage('আগে Gemini API key বসাও।');return;}
  localStorage.setItem('worldloop_gemini_key',key);
  $('apiKey').value='';
  addMessage('API key এই ডিভাইসে সেভ হয়েছে।');
}
function sendMessage(){
  const text=$('prompt').value.trim(); if(!text)return;
  $('prompt').value=''; handleText(text);
}
function handleText(text){
  addMessage(text,'user');
  const q=text.toLowerCase();
  if(q.includes('ইউটিউব')||q.includes('youtube')){runCommand('youtube');reply('YouTube খোলার চেষ্টা করছি।');return;}
  if(q.includes('ক্যামেরা')||q.includes('camera')){runCommand('camera');reply('ক্যামেরা খোলার চেষ্টা করছি।');return;}
  if(q.includes('সেটিং')||q.includes('settings')){runCommand('settings');reply('Settings খুলছি।');return;}
  if(q.includes('ব্যাটারি')||q.includes('battery')){showBattery();reply('তোমার ব্যাটারির তথ্য দেখালাম।');return;}
  if(q.includes('সময়')||q.includes('time')||q.includes('তারিখ')||q.includes('date')){showDateTime();return;}
  if(q.includes('অ্যালার্ম')||q.includes('alarm')){runCommand('alarm');reply('Alarm app খুলছি।');return;}
  if(q.includes('ম্যাপ')||q.includes('maps')){runCommand('maps');reply('Maps খুলছি।');return;}
  if(q.includes('ক্যালেন্ডার')||q.includes('calendar')){runCommand('calendar');reply('Calendar খুলছি।');return;}
  if(q.includes('সার্চ')||q.includes('search')||q.includes('গুগল')){window.Android?.openWebsite('https://www.google.com/search?q='+encodeURIComponent(text));return;}
  askGemini(text);
}
function reply(text){addMessage(text);if(window.Android)Android.speak(text);}
async function askGemini(prompt){
  const key=localStorage.getItem('worldloop_gemini_key');
  if(!key){reply('AI Chat চালাতে Settings অংশে নিজের Gemini API key যোগ করো। Voice command ও ফোনের quick actions এখনই ব্যবহার করতে পারবে।');return;}
  $('status').textContent='AI ভাবছে...';
  try{
    const response=await fetch('https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key='+encodeURIComponent(key),{
      method:'POST',headers:{'Content-Type':'application/json'},
      body:JSON.stringify({contents:[{parts:[{text:'তুমি WORLD LOOP AI, একজন সহায়ক বাংলা ও ইংরেজি ব্যক্তিগত সহকারী। সংক্ষিপ্ত ও পরিষ্কার উত্তর দাও। প্রশ্ন: '+prompt}]}]})
    });
    const data=await response.json();
    if(!response.ok) throw new Error(data.error?.message||'API error');
    const answer=data.candidates?.[0]?.content?.parts?.map(p=>p.text||'').join('')||'উত্তর পাওয়া যায়নি।';
    reply(answer); $('status').textContent='SYSTEM ONLINE';
  }catch(e){reply('AI সংযোগে সমস্যা: '+e.message);$('status').textContent='সংযোগ পরীক্ষা করো';}
}
window.addEventListener('load',()=>{const k=localStorage.getItem('worldloop_gemini_key');if(k)$('apiKey').placeholder='Gemini API key সেভ করা আছে';});


function showDateTime(){
  const d=new Date();
  const out='আজ '+d.toLocaleDateString('bn-BD',{weekday:'long',year:'numeric',month:'long',day:'numeric'})+
    '\nসময় '+d.toLocaleTimeString('bn-BD');
  reply(out);
}
function openSearch(){
  const q=prompt('কী সার্চ করতে চাও?');
  if(q && window.Android) Android.openWebsite('https://www.google.com/search?q='+encodeURIComponent(q));
}
function calculate(){
  const expr=prompt('হিসাব লিখো (যেমন 25*4+10):');
  if(!expr)return;
  if(!/^[0-9+*/().%\\s-]+$/.test(expr)){reply('শুধু সংখ্যা ও + - * / ( ) ব্যবহার করো।');return;}
  try{
    const result=Function('"use strict";return ('+expr+')')();
    reply('হিসাবের ফল: '+result);
  }catch(e){reply('হিসাবটি বুঝতে পারিনি।');}
}
function saveNote(){
  const value=$('noteText').value.trim();
  if(!value){reply('আগে নোট লেখো।');return;}
  localStorage.setItem('worldloop_note',value);
  $('savedNote').textContent='Saved: '+value;
  reply('তোমার নোট সেভ হয়েছে।');
}
window.addEventListener('load',()=>{
  const k=localStorage.getItem('worldloop_gemini_key');
  if(k)$('apiKey').placeholder='Gemini API key সেভ করা আছে';
  const note=localStorage.getItem('worldloop_note');
  if(note){$('noteText').value=note;$('savedNote').textContent='Saved: '+note;}
});
