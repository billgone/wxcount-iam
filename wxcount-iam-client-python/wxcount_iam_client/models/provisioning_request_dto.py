  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from datetime import datetime
from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr
from typing import Any, ClassVar, Dict, List, Optional
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class ProvisioningRequestDto(BaseModel):
     # noqa: E501
    current_step: Optional[StrictInt] = Field(default=None, alias="currentStep")
    request_id: Optional[StrictInt] = Field(default=None, alias="requestId")
    request_type: Optional[StrictStr] = Field(default=None, alias="requestType")
    status: Optional[StrictStr] = None
    tenant_code: Optional[StrictStr] = Field(default=None, alias="tenantCode")
    updated_at: Optional[datetime] = Field(default=None, alias="updatedAt")
    __properties: ClassVar[List[str]] = ["currentStep", "requestId", "requestType", "status", "tenantCode", "updatedAt"]

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "currentStep": obj.get("currentStep"),
            "requestId": obj.get("requestId"),
            "requestType": obj.get("requestType"),
            "status": obj.get("status"),
            "tenantCode": obj.get("tenantCode"),
            "updatedAt": obj.get("updatedAt")
        })
        return _obj
