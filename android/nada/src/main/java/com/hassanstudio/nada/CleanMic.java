package com.hassanstudio.nada;
import android.media.*;
import android.media.audiofx.NoiseSuppressor;
import android.os.ParcelFileDescriptor;
import android.content.Intent;
import android.speech.RecognizerIntent;
import java.io.*;
final class CleanMic {
 AudioRecord mic; NoiseSuppressor suppressor;
 ParcelFileDescriptor[] pipe;volatile boolean done;
 boolean open(Intent r){
  try{
   if(android.os.Build.VERSION.SDK_INT<33||!NoiseSuppressor.isAvailable())return false;
   int mono=AudioFormat.CHANNEL_IN_MONO, pcm=AudioFormat.ENCODING_PCM_16BIT;
   mic=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,16000,mono,pcm,Math.max(6400,AudioRecord.getMinBufferSize(16000,mono,pcm)*2));
   if(mic.getState()!=AudioRecord.STATE_INITIALIZED)throw new IOException();
   suppressor=NoiseSuppressor.create(mic.getAudioSessionId());
   if(suppressor==null||suppressor.setEnabled(true)!=0||!suppressor.getEnabled())throw new IOException();
   pipe=ParcelFileDescriptor.createPipe();
   mic.startRecording();
   if(mic.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException();
   r.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE,pipe[0]).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT,1).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING,pcm).putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE,16000);
   new Thread(()->{
    byte[] buf=new byte[640];
    try(OutputStream out=new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])){
     while(!done){int n=mic.read(buf,0,buf.length);if(n<=0)break;out.write(buf,0,n);}
    }catch(Exception ignored){}
   },"NadaMic").start();
   return true;
  }catch(Exception ex){close();return false;}
 }
 void close(){
  done=true;
  if(pipe!=null)for(ParcelFileDescriptor fd:pipe)try{fd.close();}catch(Exception ignored){}
  if(mic!=null){try{mic.stop();}catch(Exception ignored){}}
  if(suppressor!=null)suppressor.release();
  if(mic!=null)mic.release();
 }
}