/**
 * Ejemplo de Cloud Function para enviar push cuando se crea una postulación.
 * Requiere: firebase deploy --only functions
 *
 * npm install firebase-functions firebase-admin
 */
const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

exports.notificarNuevaPostulacion = functions.database
  .ref("/postulaciones/{postulacionId}")
  .onCreate(async (snapshot, context) => {
    const postulacion = snapshot.val();
    const mascotaSnap = await admin
      .database()
      .ref(`/mascotas/${postulacion.id_mascota}`)
      .once("value");
    const mascota = mascotaSnap.val();
    if (!mascota) return null;

    const rescatistaSnap = await admin
      .database()
      .ref(`/usuarios/${mascota.id_rescatista}/fcm_token`)
      .once("value");
    const token = rescatistaSnap.val();
    if (!token) return null;

    return admin.messaging().send({
      token,
      notification: {
        title: "Nueva postulación",
        body: `Alguien quiere adoptar a ${mascota.nombre}`,
      },
    });
  });
