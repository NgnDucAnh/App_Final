const express = require("express");
const admin = require("firebase-admin");

if (!admin.apps.length) {
  admin.initializeApp({
    credential: admin.credential.applicationDefault(),
  });
}

const db = admin.firestore();
const router = express.Router();

router.get("/", async (req, res) => {
  try {
    const univerList = await db.collection("universities").get();
    const universities = univerList.docs.map((doc) => ({
      id: doc.id,
      ...doc.data(),
    }));

    res.json(universities);
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server" });
  }
});

router.get("/:schoolId/programs", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const programsSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("programs")
      .get();

    const programsList = programsSnap.docs.map((doc) => ({
      id: doc.id,
      ...doc.data(),
    }));

    res.json({
      schoolId: schoolId,
      program: programsList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server" });
  }
});
router.get("/:schoolId/CLB", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "School not found" });
    }

    const CLBSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("CLB")
      .get();

    const CLBList = CLBSnap.docs.map((doc) => ({
      id: doc.id,
      imgclb: doc.data().imgclb || "",
      linkface: doc.data().linkface || "",
      namechunghiem: doc.data().namechungiem || "",
      nameclb: doc.data().nameclb || "",
    }));

    if (CLBList.length === 0) {
      return res.status(200).json({
        schoolId: schoolId,
        CLB: CLBList,
        message: "No clubs found for this school",
      });
    }

    res.status(200).json({
      schoolId: schoolId,
      CLB: CLBList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});
router.get("/:schoolId/programs/:programsId/curriculum", async (req, res) => {
  try {
    const { schoolId, programsId } = req.params;

    const curriculumSnapshot = await db
      .collection(`universities/${schoolId}/programs/${programsId}/curriculum`)
      .get();
    const result = [];
    curriculumSnapshot.forEach((doc) => {
      console.log(doc.id, " => ", doc.data());
      result.push({
        ky_id: doc.id,
        ...doc.data(),
      });
    });
    if (result.length === 0) {
      return res.status(404).json({ message: "Không tìm thấy môn học" });
    }

    res.status(200).json({
      schoolId,
      programsId,
      curriculum: result,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server" });
  }
});

router.get("/:schoolId/professors", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const professorsSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("professors")
      .get();

    if (professorsSnap.empty) {
      return res
        .status(404)
        .json({ message: "Không tìm thấy giáo sư nào cho trường này." });
    }

    const professorsList = professorsSnap.docs.map((doc) => ({
      id: doc.id,
      ...doc.data(),
    }));

    res.status(200).json({
      schoolId: schoolId,
      professors: professorsList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server nội bộ" });
  }
});
router.get("/:schoolId/partners", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const partnersSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("partners")
      .get();

    if (partnersSnap.empty) {
      return res
        .status(404)
        .json({ message: "Không tìm thấy đối tác nào cho trường này." });
    }

    const partnersList = partnersSnap.docs.map((doc) => ({
      id: doc.id,
      ...doc.data(),
    }));

    res.status(200).json({
      schoolId: schoolId,
      partners: partnersList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server nội bộ" });
  }
});
router.get("/:schoolId/employment", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const employmentSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("employment")
      .get();

    if (employmentSnap.empty) {
      return res
        .status(404)
        .json({ message: "Không tìm thấy dữ liệu việc làm cho trường này." });
    }

    const employmentList = employmentSnap.docs.map((doc) => ({
      id: doc.id,
      ...doc.data(),
    }));

    res.status(200).json({
      schoolId: schoolId,
      employment: employmentList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server nội bộ" });
  }
});
router.get("/:schoolId/news/:data", async (req, res) => {
  try {
    const { schoolId, data } = req.params;
    const docSnap = db
      .collection("universities")
      .doc(schoolId)
      .collection("news")
      .doc(data);

    const doc = await docSnap.get();
    res.json(doc.data());
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server" });
  }
});
router.get("/:schoolId/admission-scores", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const admissionScoresSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("admission_scores")
      .get();

    if (admissionScoresSnap.empty) {
      return res.status(404).json({
        message: "Không tìm thấy dữ liệu điểm tuyển sinh cho trường này.",
      });
    }
    const admissionScoresList = admissionScoresSnap.docs.map((doc) => ({
      id: doc.id,
      ...doc.data(),
    }));

    res.status(200).json({
      schoolId: schoolId,
      admissionScores: admissionScoresList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: "Lỗi server nội bộ" });
  }
});

router.get("/:schoolId/HocBong", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "School not found" });
    }

    const HocBongSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("HocBong")
      .get();

    const HocBongList = HocBongSnap.docs.map((doc) => ({
      id: doc.id,
      imghb: doc.data().imghb || "",
      datehb: doc.data().datehb || "",
      texthb: doc.data().texthb || "",
    }));

    if (HocBongList.length === 0) {
      return res.status(200).json({
        schoolId: schoolId,
        HocBong: HocBongList,
        message: "No schoolarship found for this school",
      });
    }

    res.status(200).json({
      schoolId: schoolId,
      HocBong: HocBongList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});

router.get("/:schoolId/HoatDongSinhVien", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "School not found" });
    }

    const hdsvSnap = await db
      .collection("universities")
      .doc(schoolId)
      .collection("HoatDongSinhVien")
      .get();

    const hdsvList = hdsvSnap.docs.map((doc) => ({
      id: doc.id,
      datehdsv: doc.data().datehdsv || "",
      imghdsv: doc.data().imghdsv || "",
      texthdsv: doc.data().texthdsv || "",
    }));

    if (hdsvList.length === 0) {
      return res.status(200).json({
        schoolId: schoolId,
        HoatDongSinhVien: hdsList,
        message: "No student activities found for this school",
      });
    }

    res.status(200).json({
      schoolId: schoolId,
      HoatDongSinhVien: hdsvList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});

router.get("/:schoolId/faq", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "School not found" });
    }

    const faqSnapshot = await db
      .collection("universities")
      .doc(schoolId)
      .collection("faq")
      .get();

    const faqList = faqSnapshot.docs.map((doc) => ({
      id: doc.id,
      question: doc.data().question || "",
      answer: doc.data().answer || "",
    }));

    if (faqList.length === 0) {
      return res.status(200).json({
        schoolId: schoolId,
        faq: faqList,
        message: "No FAQs found for this school",
      });
    }

    res.status(200).json({
      schoolId: schoolId,
      faq: faqList,
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});

router.get("/:schoolId/nguonnhanluc", async (req, res) => {
  try {
    const { schoolId } = req.params;

    // Kiểm tra xem trường có tồn tại không
    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "Không tìm thấy trường" });
    }

    // Lấy dữ liệu nguồn nhân lực từ tài liệu 'nn1' trong collection 'nguonnhanluc'
    const hrDoc = await db
      .collection("universities")
      .doc(schoolId)
      .collection("nguonnhanluc")
      .doc("nnl")
      .get();

    if (!hrDoc.exists) {
      return res.status(200).json({
        schoolId: schoolId,
        nguonnhanluc: {
          description: "",
          imageUrl: "",
        },
        message: "Không tìm thấy dữ liệu nguồn nhân lực cho trường này",
      });
    }

    const hrData = {
      description: hrDoc.data().description || "",
      imageUrl: hrDoc.data().imageUrl || "",
    };

    res.status(200).json({
      schoolId: schoolId,
      nguonnhanluc: hrData,
    });
  } catch (error) {
    console.error("Lỗi Firestore:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});

router.get("/:schoolId/cosovatchat", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "School not found" });
    }

    // Lấy mô tả và hình ảnh chính từ document 'info'
    const infoDoc = await db
      .collection("universities")
      .doc(schoolId)
      .collection("cosovatchat")
      .doc("info")
      .get();

    const infoData = infoDoc.exists
      ? infoDoc.data()
      : { description: "", mainImageUrl: "" };

    // Lấy danh sách hình ảnh phụ từ collection 'cosovatchat_images'
    const imagesSnapshot = await db
      .collection("universities")
      .doc(schoolId)
      .collection("cosovatchat_images")
      .get();

    const imagesList = imagesSnapshot.docs.map((doc) => ({
      id: doc.id,
      imageUrl: doc.data().imageUrl || "",
    }));

    if (!infoDoc.exists && imagesList.length === 0) {
      return res.status(200).json({
        schoolId: schoolId,
        cosovatchat: {
          description: infoData.description,
          mainImageUrl: infoData.mainImageUrl,
          images: imagesList,
        },
        message: "No data found for this school",
      });
    }

    res.status(200).json({
      schoolId: schoolId,
      cosovatchat: {
        description: infoData.description,
        mainImageUrl: infoData.mainImageUrl,
        images: imagesList,
      },
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});

router.get("/:schoolId/cocautochuc", async (req, res) => {
  try {
    const { schoolId } = req.params;

    const schoolDoc = await db.collection("universities").doc(schoolId).get();
    if (!schoolDoc.exists) {
      return res.status(404).json({ message: "School not found" });
    }

    // Lấy hình ảnh sơ đồ tổ chức từ document 'info'
    const infoDoc = await db
      .collection("universities")
      .doc(schoolId)
      .collection("cocautochuc")
      .doc("info")
      .get();

    const infoData = infoDoc.exists ? infoDoc.data() : { mainImageUrl: "" };

    // Lấy danh sách các đơn vị từ collection 'cocautochuc_units'
    const unitsSnapshot = await db
      .collection("universities")
      .doc(schoolId)
      .collection("cocautochuc_units")
      .get();

    const unitsList = unitsSnapshot.docs.map((doc) => ({
      id: doc.id,
      logoUrl: doc.data().logoUrl || "",
      title: doc.data().title || "",
      phone: doc.data().phone || "",
      email: doc.data().email || "",
      address: doc.data().address || "",
    }));

    if (!infoDoc.exists && unitsList.length === 0) {
      return res.status(200).json({
        schoolId: schoolId,
        cocautochuc: {
          mainImageUrl: infoData.mainImageUrl,
          units: unitsList,
        },
        message: "No data found for this school",
      });
    }

    res.status(200).json({
      schoolId: schoolId,
      cocautochuc: {
        mainImageUrl: infoData.mainImageUrl,
        units: unitsList,
      },
    });
  } catch (error) {
    console.error("Firestore error:", error);
    res.status(500).json({ message: error.message || "Lỗi server" });
  }
});
module.exports = router;
